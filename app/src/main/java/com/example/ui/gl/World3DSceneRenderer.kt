package com.example.ui.gl

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.data.model.CameraMode
import com.example.data.model.DistrictVenue
import com.example.data.model.HOME_GRID_COLS
import com.example.data.model.HOME_GRID_ROWS
import com.example.data.model.HOME_LOT_CENTER_X
import com.example.data.model.HOME_LOT_CENTER_Z
import com.example.data.model.HOME_LOT_DEPTH
import com.example.data.model.HOME_LOT_WIDTH
import com.example.data.model.HOME_TILE_SIZE
import com.example.data.model.HomeFloorStyle
import com.example.data.model.HomeWallSegment
import com.example.data.model.HomeWallStyle
import com.example.data.model.PlacedFurniture
import com.example.data.model.PlayerProfile
import com.example.data.model.RoutineActivity
import com.example.data.model.SimMood
import com.example.data.model.SimNpcState
import com.example.data.model.StreetCatState
import com.example.data.model.TimeMood
import com.example.data.model.VehicleKind
import com.example.data.model.VehicleState
import com.example.data.model.WallOrientation
import com.example.data.model.WallVisibilityMode
import com.example.data.model.homeGridToWorld
import com.example.data.model.wallEdgeWorldCenter
import com.example.data.model.worldToHomeGrid
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class WorldRenderSnapshot(
    val profile: PlayerProfile,
    val playerX: Float,
    val playerZ: Float,
    val playerFacing: Float,
    val walkPhase: Float,
    val isMoving: Boolean,
    val isRunning: Boolean,
    val isSeated: Boolean,
    val isSleeping: Boolean,
    val simMood: SimMood,
    val simNpcs: List<SimNpcState>,
    val walls: List<HomeWallSegment>,
    val furniture: List<PlacedFurniture>,
    val vehicles: List<VehicleState>,
    val cats: List<StreetCatState> = emptyList(),
    val cameraMode: CameraMode,
    val cameraYaw: Float,
    val cameraPitchOffset: Float,
    val cameraZoom: Float,
    val wallVisibility: WallVisibilityMode,
    val isBuildMode: Boolean,
    val selectedFurnitureId: String?,
    val timeMood: TimeMood,
    val timeSec: Float,
    val activeVehicleId: Int? = null,
    val activeVehicleKind: VehicleKind? = null,
    val activeVehicleBob: Float = 0f
)

sealed interface RayPickResult {
    data class PickedSim(val sim: SimNpcState) : RayPickResult
    data class PickedCat(val cat: StreetCatState) : RayPickResult
    data class PickedFurniture(val item: PlacedFurniture) : RayPickResult
    data class PickedWallEdge(val gx: Int, val gz: Int, val orientation: WallOrientation, val existing: HomeWallSegment?) : RayPickResult
    data class PickedHomeTile(val gx: Int, val gz: Int) : RayPickResult
    data class PickedVenue(val venue: DistrictVenue) : RayPickResult
    data class PickedVehicle(val vehicle: VehicleState) : RayPickResult
    data class PickedGround(val x: Float, val z: Float) : RayPickResult
}

class World3DSceneRenderer : GLSurfaceView.Renderer {
    @Volatile
    var snapshot: WorldRenderSnapshot? = null

    private val shader = GlShaderProgram()
    private val meshes = MeshLibrary()
    private val simRenderer = Sim3DRenderer(shader, meshes)
    private val envRenderer = FurnitureAndCity3DRenderer(shader, meshes)

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val invVpMatrix = FloatArray(16)
    private val camPos = FloatArray(3)
    private var viewW = 1
    private var viewH = 1

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glCullFace(GLES20.GL_BACK)
        shader.compile()
        meshes.uploadAll()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        viewW = width.coerceAtLeast(1)
        viewH = height.coerceAtLeast(1)
        GLES20.glViewport(0, 0, viewW, viewH)
        val aspect = viewW.toFloat() / viewH.toFloat()
        Matrix.perspectiveM(projMatrix, 0, 44f, aspect, 0.5f, 190f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val snap = snapshot ?: return
        val (skyR, skyG, skyB, sunDir, sunCol, skyAmb, gndAmb) = lightingForTime(snap.timeMood)

        GLES20.glClearColor(skyR, skyG, skyB, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        // Compute 360° orbit camera around player (or house center in build mode, or cinematic vehicle chase/deck view)
        val onFerry = snap.activeVehicleKind == VehicleKind.FERRY
        val inCar = snap.activeVehicleKind == VehicleKind.CAR || snap.activeVehicleKind == VehicleKind.TAXI
        val waveSwayX = if (onFerry) sin(snap.timeSec * 0.9f) * 0.25f else 0f
        val waveSwayY = if (onFerry) sin(snap.timeSec * 1.4f) * 0.16f else 0f

        val targetX = if (snap.isBuildMode) HOME_LOT_CENTER_X else snap.playerX + waveSwayX
        val targetY = when {
            snap.isBuildMode -> 0.5f
            onFerry -> 2.1f + snap.activeVehicleBob
            inCar -> 1.1f
            snap.cameraMode == CameraMode.CLOSEUP -> 1.35f
            else -> 1.05f
        }
        val targetZ = if (snap.isBuildMode) HOME_LOT_CENTER_Z else snap.playerZ

        val baseDist = when {
            snap.isBuildMode -> 19.5f
            onFerry -> 16.5f
            inCar -> 11.2f
            else -> snap.cameraMode.defaultDistance
        }
        val dist = (baseDist / snap.cameraZoom.coerceIn(0.45f, 2.4f)).coerceIn(3.4f, 44f)
        val basePitch = when {
            onFerry -> 0.34f
            inCar -> 0.36f
            else -> snap.cameraMode.pitchRad
        }
        val pitch = (basePitch + snap.cameraPitchOffset).coerceIn(0.14f, 1.25f)
        val yaw = snap.cameraYaw

        val horiz = dist * cos(pitch)
        val camX = targetX + sin(yaw) * horiz
        val camY = targetY + dist * sin(pitch) + waveSwayY
        val camZ = targetZ + cos(yaw) * horiz

        camPos[0] = camX; camPos[1] = camY; camPos[2] = camZ

        Matrix.setLookAtM(viewMatrix, 0, camX, camY, camZ, targetX, targetY, targetZ, 0f, 1f, 0f)
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)
        Matrix.invertM(invVpMatrix, 0, vpMatrix, 0)

        shader.use()
        shader.setEnvironment(
            sunDir = sunDir,
            sunColor = sunCol,
            skyColor = skyAmb,
            groundColor = gndAmb,
            camPos = camPos,
            fogColor = floatArrayOf(skyR, skyG, skyB),
            fogStart = 64f,
            fogEnd = 148f
        )

        // 1. Open world city, bay, beach, streets, venues, Galata Tower, trees, vehicles & street cats
        envRenderer.drawEnvironment(vpMatrix, snap.vehicles, snap.cats, snap.timeSec)

        // 2. Player's 10x8 Sims 4 lot, floor tiles, walls, doors, windows
        val floorStyle = HomeFloorStyle.entries.firstOrNull { it.name == snap.profile.homeFloorStyle } ?: HomeFloorStyle.OAK_PARQUET
        val wallStyle = HomeWallStyle.entries.firstOrNull { it.name == snap.profile.homeWallStyle } ?: HomeWallStyle.WARM_PLASTER
        envRenderer.drawHomeLotAndArchitecture(
            vpMatrix = vpMatrix,
            floorStyle = floorStyle,
            wallStyle = wallStyle,
            walls = snap.walls,
            wallVisibility = snap.wallVisibility,
            isBuildMode = snap.isBuildMode,
            camX = camX,
            camZ = camZ
        )

        // 3. Detailed 3D Furniture
        for (item in snap.furniture) {
            envRenderer.drawFurnitureItem(
                vpMatrix = vpMatrix,
                item = item,
                isSelected = snap.selectedFurnitureId == item.id,
                isHoveredMove = false,
                timeSec = snap.timeSec
            )
        }

        // 4. Autonomous NPC Sims + Spouse + Child
        for (npc in snap.simNpcs) {
            val npcAppear = SimAppearanceParams(
                skinTone = npc.skinTone,
                hairStyle = npc.hairStyle,
                hairColor = npc.hairColor,
                eyeColor = "#3B2D22",
                outfitStyle = npc.outfitStyle,
                outfitColor = npc.outfitColor,
                glassesOn = false,
                bodyHeight = if (npc.isChild) 0.68f else npc.bodyHeight,
                bodyBuild = npc.bodyBuild,
                shoulderWidth = 1.0f,
                faceRoundness = 1.0f
            )
            val moving = npc.routine == RoutineActivity.STROLL || npc.routine == RoutineActivity.PLAY
            val sleeping = npc.routine == RoutineActivity.SLEEP
            val seated = npc.routine == RoutineActivity.COFFEE || npc.routine == RoutineActivity.WORK
            val npcMood = when {
                npc.romance >= 55 -> com.example.data.model.SimMood.FLIRTY
                npc.routine == RoutineActivity.WORK -> com.example.data.model.SimMood.FOCUSED
                npc.routine == RoutineActivity.PLAY -> com.example.data.model.SimMood.ENERGIZED
                else -> com.example.data.model.SimMood.HAPPY
            }
            simRenderer.drawSim(
                vpMatrix = vpMatrix,
                x = npc.posX,
                y = 0.05f,
                z = npc.posZ,
                facingRad = npc.facing,
                appearance = npcAppear,
                walkPhase = snap.timeSec * 5.2f + npc.posX,
                isMoving = moving,
                isRunning = npc.routine == RoutineActivity.PLAY,
                isSeated = seated,
                isSleeping = sleeping,
                isTalking = false,
                timeSec = snap.timeSec,
                plumbobColorHex = null,
                mood = npcMood
            )
        }

        // 5. Active Player Sim with anatomical customization + floating Plumbob
        // (Hidden inside car/taxi cabin; shown standing on upper deck when riding the ferry!)
        val inCarCabin = snap.activeVehicleKind == VehicleKind.CAR || snap.activeVehicleKind == VehicleKind.TAXI
        if (!snap.isBuildMode && !inCarCabin) {
            val p = snap.profile
            val playerAppear = SimAppearanceParams(
                skinTone = p.skinTone,
                hairStyle = p.hairStyle,
                hairColor = p.hairColor,
                eyeColor = p.eyeColor,
                outfitStyle = p.outfitStyle,
                outfitColor = p.outfitColor,
                glassesOn = p.glassesOn,
                bodyHeight = p.bodyHeight,
                bodyBuild = p.bodyBuild,
                shoulderWidth = p.shoulderWidth,
                faceRoundness = p.faceRoundness
            )
            val playerY = if (snap.activeVehicleKind == VehicleKind.FERRY) 1.88f + snap.activeVehicleBob else 0.05f
            simRenderer.drawSim(
                vpMatrix = vpMatrix,
                x = snap.playerX,
                y = playerY,
                z = snap.playerZ,
                facingRad = snap.playerFacing,
                appearance = playerAppear,
                walkPhase = snap.walkPhase,
                isMoving = snap.isMoving,
                isRunning = snap.isRunning,
                isSeated = snap.isSeated,
                isSleeping = snap.isSleeping,
                isTalking = false,
                timeSec = snap.timeSec,
                plumbobColorHex = snap.simMood.plumbobHex,
                mood = snap.simMood
            )
        }
    }

    fun pickWorldTarget(screenX: Float, screenY: Float): RayPickResult? {
        val snap = snapshot ?: return null
        val inv = invVpMatrix.copyOf()
        val ray = GlMath.unprojectRay(screenX, screenY, viewW, viewH, inv) ?: return null

        // In Build Mode: check wall edges first if close, then furniture boxes, then home tiles
        if (snap.isBuildMode) {
            val furnHit = pickFurniture(ray, snap.furniture)
            if (furnHit != null) return RayPickResult.PickedFurniture(furnHit)

            val groundHit = GlMath.rayIntersectGround(ray, 0.05f)
            if (groundHit != null) {
                val (gxWorld, gzWorld) = groundHit
                val wallPick = findClosestWallEdge(gxWorld, gzWorld, snap.walls)
                if (wallPick != null) return wallPick
                val tile = worldToHomeGrid(gxWorld, gzWorld)
                if (tile != null) return RayPickResult.PickedHomeTile(tile.first, tile.second)
            }
            return null
        }

        // Live Mode: check Sims, then Furniture, then Venues, then Ground walk point
        var bestT = Float.MAX_VALUE
        var bestNpc: SimNpcState? = null
        for (npc in snap.simNpcs) {
            val t = GlMath.rayIntersectBox(
                ray,
                npc.posX - 0.55f, 0f, npc.posZ - 0.55f,
                npc.posX + 0.55f, 2.0f, npc.posZ + 0.55f
            )
            if (t != null && t < bestT) {
                bestT = t
                bestNpc = npc
            }
        }
        if (bestNpc != null) return RayPickResult.PickedSim(bestNpc)

        // Street cats
        for (cat in snap.cats) {
            val t = GlMath.rayIntersectBox(
                ray,
                cat.posX - 0.50f, 0f, cat.posZ - 0.50f,
                cat.posX + 0.50f, 0.85f, cat.posZ + 0.50f
            )
            if (t != null) return RayPickResult.PickedCat(cat)
        }

        // Driveable cars, taxis & rideable ferries
        for (v in snap.vehicles) {
            if (v.kind == VehicleKind.TRAM) continue
            val half = if (v.kind == VehicleKind.FERRY) 3.8f else 1.8f
            val hMax = if (v.kind == VehicleKind.FERRY) 3.2f else 1.9f
            val t = GlMath.rayIntersectBox(
                ray,
                v.x - half, 0f, v.z - half,
                v.x + half, hMax, v.z + half
            )
            if (t != null) return RayPickResult.PickedVehicle(v)
        }

        val furnHit = pickFurniture(ray, snap.furniture)
        if (furnHit != null) return RayPickResult.PickedFurniture(furnHit)

        for (venue in DistrictVenue.entries) {
            val t = GlMath.rayIntersectBox(
                ray,
                venue.x - venue.width * 0.5f, 0f, venue.z - venue.depth * 0.5f,
                venue.x + venue.width * 0.5f, venue.height + 0.8f, venue.z + venue.depth * 0.5f
            )
            if (t != null) return RayPickResult.PickedVenue(venue)
        }

        val ground = GlMath.rayIntersectGround(ray, 0.05f) ?: return null
        return RayPickResult.PickedGround(ground.first, ground.second)
    }

    private fun pickFurniture(ray: Ray3D, items: List<PlacedFurniture>): PlacedFurniture? {
        var bestT = Float.MAX_VALUE
        var best: PlacedFurniture? = null
        for (item in items) {
            val (fx, fz) = homeGridToWorld(item.gridX, item.gridZ)
            val half = HOME_TILE_SIZE * 0.44f
            val t = GlMath.rayIntersectBox(
                ray,
                fx - half, 0f, fz - half,
                fx + half, 1.65f, fz + half
            )
            if (t != null && t < bestT) {
                bestT = t
                best = item
            }
        }
        return best
    }

    private fun findClosestWallEdge(wx: Float, wz: Float, walls: List<HomeWallSegment>): RayPickResult.PickedWallEdge? {
        val minX = HOME_LOT_CENTER_X - HOME_LOT_WIDTH * 0.5f
        val minZ = HOME_LOT_CENTER_Z - HOME_LOT_DEPTH * 0.5f
        val maxX = minX + HOME_LOT_WIDTH
        val maxZ = minZ + HOME_LOT_DEPTH
        if (wx < minX - 0.5f || wx > maxX + 0.5f || wz < minZ - 0.5f || wz > maxZ + 0.5f) return null

        val fx = (wx - minX) / HOME_TILE_SIZE
        val fz = (wz - minZ) / HOME_TILE_SIZE
        val nearXLine = kotlin.math.round(fx).toInt().coerceIn(0, HOME_GRID_COLS)
        val nearZLine = kotlin.math.round(fz).toInt().coerceIn(0, HOME_GRID_ROWS)
        val distToVertical = abs(fx - nearXLine)
        val distToHorizontal = abs(fz - nearZLine)

        val threshold = 0.24f
        if (distToHorizontal < threshold && distToHorizontal <= distToVertical) {
            val gx = fx.toInt().coerceIn(0, HOME_GRID_COLS - 1)
            val existing = walls.firstOrNull { it.orientation == WallOrientation.NORTH && it.gridX == gx && it.gridZ == nearZLine }
            return RayPickResult.PickedWallEdge(gx, nearZLine, WallOrientation.NORTH, existing)
        }
        if (distToVertical < threshold) {
            val gz = fz.toInt().coerceIn(0, HOME_GRID_ROWS - 1)
            val existing = walls.firstOrNull { it.orientation == WallOrientation.WEST && it.gridX == nearXLine && it.gridZ == gz }
            return RayPickResult.PickedWallEdge(nearXLine, gz, WallOrientation.WEST, existing)
        }
        return null
    }

    private data class LightEnv(
        val r: Float, val g: Float, val b: Float,
        val sunDir: FloatArray, val sunCol: FloatArray,
        val skyAmb: FloatArray, val gndAmb: FloatArray
    )

    private fun lightingForTime(mood: TimeMood): LightEnv = when (mood) {
        TimeMood.MORNING -> LightEnv(
            0.60f, 0.80f, 0.94f,
            floatArrayOf(0.55f, 0.82f, 0.42f),
            floatArrayOf(1.00f, 0.97f, 0.90f),
            floatArrayOf(0.68f, 0.82f, 0.98f),
            floatArrayOf(0.46f, 0.42f, 0.36f)
        )
        TimeMood.GOLDEN -> LightEnv(
            0.86f, 0.64f, 0.50f,
            floatArrayOf(-0.68f, 0.45f, 0.58f),
            floatArrayOf(1.00f, 0.74f, 0.48f),
            floatArrayOf(0.84f, 0.64f, 0.68f),
            floatArrayOf(0.42f, 0.32f, 0.28f)
        )
        TimeMood.NIGHT -> LightEnv(
            0.10f, 0.14f, 0.24f,
            floatArrayOf(0.35f, 0.76f, -0.52f),
            floatArrayOf(0.46f, 0.54f, 0.76f),
            floatArrayOf(0.24f, 0.30f, 0.46f),
            floatArrayOf(0.16f, 0.16f, 0.22f)
        )
    }
}
