package com.example.ui.gl

import android.opengl.GLES20
import com.example.data.model.DistrictVenue
import com.example.data.model.FurnitureKind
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
import com.example.data.model.VehicleKind
import com.example.data.model.VehicleState
import com.example.data.model.WallKind
import com.example.data.model.WallOrientation
import com.example.data.model.WallVisibilityMode
import com.example.data.model.homeGridToWorld
import com.example.data.model.wallEdgeWorldCenter
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class FurnitureAndCity3DRenderer(
    private val shader: GlShaderProgram,
    private val meshes: MeshLibrary
) {
    private val grassCol = floatArrayOf(0.41f, 0.56f, 0.36f, 1f)
    private val grassDarkCol = floatArrayOf(0.34f, 0.48f, 0.30f, 1f)
    private val roadCol = floatArrayOf(0.20f, 0.22f, 0.25f, 1f)
    private val sidewalkCol = floatArrayOf(0.76f, 0.74f, 0.69f, 1f)
    private val roadLineCol = floatArrayOf(0.95f, 0.80f, 0.28f, 1f)
    private val seaCol = floatArrayOf(0.11f, 0.55f, 0.68f, 1f)
    private val sandCol = floatArrayOf(0.87f, 0.78f, 0.59f, 1f)
    private val mountainCol = floatArrayOf(0.39f, 0.46f, 0.48f, 1f)
    private val woodDark = floatArrayOf(0.36f, 0.23f, 0.14f, 1f)
    private val woodLight = floatArrayOf(0.62f, 0.44f, 0.28f, 1f)
    private val glassTint = floatArrayOf(0.62f, 0.86f, 0.94f, 0.46f)
    private val metalCol = floatArrayOf(0.72f, 0.75f, 0.79f, 1f)
    private val whiteMat = floatArrayOf(0.96f, 0.95f, 0.92f, 1f)
    private val blackMat = floatArrayOf(0.13f, 0.14f, 0.17f, 1f)
    private val goldMat = floatArrayOf(0.86f, 0.68f, 0.30f, 1f)
    private val greenPlant = floatArrayOf(0.22f, 0.52f, 0.30f, 1f)
    private val trunkCol = floatArrayOf(0.45f, 0.30f, 0.18f, 1f)
    private val selGreen = floatArrayOf(0.34f, 0.90f, 0.38f, 0.45f)

    fun drawEnvironment(
        vpMatrix: FloatArray,
        vehicles: List<VehicleState>,
        timeSec: Float
    ) {
        // Expansive verdant ground terrain
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, -0.30f, -6f, sx = 120f, sy = 0.5f, sz = 72f),
            grassCol, specular = 0.02f
        )

        // Distant coastal hills along north horizon
        val hills = arrayOf(
            floatArrayOf(-38f, 5.5f, -38f, 34f, 13f, 18f),
            floatArrayOf(0f, 7.5f, -42f, 44f, 17f, 20f),
            floatArrayOf(38f, 6.0f, -39f, 36f, 14f, 18f)
        )
        for (h in hills) {
            shader.drawMesh(
                meshes.sphere, vpMatrix,
                shader.buildModelMatrix(h[0], h[1] - 3f, h[2], sx = h[3], sy = h[4], sz = h[5]),
                mountainCol, specular = 0.03f
            )
        }

        // Golden beach & Marmara sea at south (+Z > 15)
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, -0.14f, 16.0f, sx = 120f, sy = 0.25f, sz = 4.2f),
            sandCol, specular = 0.04f
        )
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, -0.35f, 38f, sx = 140f, sy = 0.4f, sz = 42f),
            seaCol, specular = 0.65f
        )

        // Paved 2-lane avenue in front of home lot (z = 10.6) + cross avenue (x = -9.6 and +9.6)
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, -0.02f, 10.6f, sx = 94f, sy = 0.08f, sz = 4.6f),
            roadCol, specular = 0.12f
        )
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, -0.02f, -10.8f, sx = 94f, sy = 0.08f, sz = 4.2f),
            roadCol, specular = 0.12f
        )
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(-10.5f, -0.02f, -2f, sx = 3.8f, sy = 0.08f, sz = 44f),
            roadCol, specular = 0.12f
        )
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(10.5f, -0.02f, -2f, sx = 3.8f, sy = 0.08f, sz = 44f),
            roadCol, specular = 0.12f
        )

        // Sidewalks around lot
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, 0.01f, 8.0f, sx = 22f, sy = 0.09f, sz = 1.4f),
            sidewalkCol, specular = 0.05f
        )

        // Dashed center stripes along main front street
        for (i in -8..8) {
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(i * 4.5f, 0.025f, 10.6f, sx = 2.0f, sy = 0.02f, sz = 0.16f),
                roadLineCol, specular = 0.1f
            )
        }

        // District 3D Buildings & Landmarks
        for (venue in DistrictVenue.entries) {
            drawVenueBuilding(vpMatrix, venue)
        }

        // Neighborhood Palm & Park Trees
        val treeSpots = arrayOf(
            -11.2f to 7.8f, 11.2f to 7.8f, -14.5f to 7.8f, 14.5f to 7.8f,
            -21.5f to 13.0f, -13.0f to 15.0f, 12.5f to 15.0f, -22.5f to -11.0f,
            23.0f to -11.0f, -6.5f to -8.5f, 6.5f to -8.5f
        )
        for ((idx, pos) in treeSpots.withIndex()) {
            drawTree(vpMatrix, pos.first, pos.second, isPalm = idx % 2 == 0, sway = sin(timeSec * 1.3f + idx) * 2.2f)
        }

        // Animated 3D Cars, Taxis & Ferry
        for (v in vehicles) {
            drawVehicle3D(vpMatrix, v)
        }
    }

    private fun drawVenueBuilding(vpMatrix: FloatArray, venue: DistrictVenue) {
        val wall = GlMath.parseHexToRgba(venue.wallHex)
        val roof = GlMath.parseHexToRgba(venue.roofHex)
        if (venue == DistrictVenue.PIER) {
            // Wooden pier planks + railing posts over turquoise water
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(venue.x, 0.25f, venue.z - 2.5f, sx = venue.width, sy = 0.35f, sz = venue.depth),
                woodDark, specular = 0.12f
            )
            for (pz in -6..2 step 2) {
                shader.drawMesh(
                    meshes.cylinder, vpMatrix,
                    shader.buildModelMatrix(venue.x - 2.8f, 0.75f, venue.z - 2.5f + pz, sx = 0.22f, sy = 1.1f, sz = 0.22f),
                    woodLight
                )
                shader.drawMesh(
                    meshes.cylinder, vpMatrix,
                    shader.buildModelMatrix(venue.x + 2.8f, 0.75f, venue.z - 2.5f + pz, sx = 0.22f, sy = 1.1f, sz = 0.22f),
                    woodLight
                )
            }
            // Wedding arch at end of pier
            shader.drawMesh(
                meshes.ring, vpMatrix,
                shader.buildModelMatrix(venue.x, 1.9f, venue.z + 1.4f, rotXDeg = 90f, sx = 2.4f, sy = 0.28f, sz = 2.4f),
                whiteMat, specular = 0.35f
            )
            return
        }

        if (venue == DistrictVenue.PARK) {
            // Gazebo pavilion
            shader.drawMesh(
                meshes.cylinder, vpMatrix,
                shader.buildModelMatrix(venue.x, 0.12f, venue.z, sx = 5.4f, sy = 0.24f, sz = 5.4f),
                sidewalkCol
            )
            for (a in 0 until 6) {
                val ang = a * (2.0 * PI / 6.0).toFloat()
                shader.drawMesh(
                    meshes.cylinder, vpMatrix,
                    shader.buildModelMatrix(venue.x + cos(ang) * 2.2f, 1.3f, venue.z + sin(ang) * 2.2f, sx = 0.18f, sy = 2.2f, sz = 0.18f),
                    whiteMat
                )
            }
            shader.drawMesh(
                meshes.cone, vpMatrix,
                shader.buildModelMatrix(venue.x, 3.0f, venue.z, sx = 5.8f, sy = 1.6f, sz = 5.8f),
                roof
            )
            return
        }

        // Main commercial building volume
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(venue.x, venue.height * 0.5f, venue.z, sx = venue.width, sy = venue.height, sz = venue.depth),
            wall, specular = 0.15f
        )
        // Roof parapet
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(venue.x, venue.height + 0.25f, venue.z, sx = venue.width + 0.4f, sy = 0.5f, sz = venue.depth + 0.4f),
            roof, specular = 0.22f
        )
        // Entrance door & lit window grid on front face (+Z)
        val frontZ = venue.z + venue.depth * 0.5f + 0.04f
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(venue.x, 1.1f, frontZ, sx = 1.4f, sy = 2.2f, sz = 0.1f),
            woodDark, specular = 0.25f
        )
        val floors = (venue.height / 2.6f).toInt().coerceIn(1, 3)
        for (fl in 0 until floors) {
            val wy = 1.5f + fl * 2.5f
            for (wx in floatArrayOf(-2.2f, 2.2f)) {
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(venue.x + wx, wy, frontZ, sx = 1.4f, sy = 1.2f, sz = 0.08f),
                    floatArrayOf(0.84f, 0.92f, 0.96f, 1f), specular = 0.75f, emission = 0.22f
                )
            }
        }
    }

    private fun drawTree(vpMatrix: FloatArray, x: Float, z: Float, isPalm: Boolean, sway: Float) {
        if (isPalm) {
            shader.drawMesh(
                meshes.limbTapered, vpMatrix,
                shader.buildModelMatrix(x, 1.7f, z, rotZDeg = sway * 0.5f, sx = 0.34f, sy = 3.4f, sz = 0.34f),
                trunkCol
            )
            for (i in 0 until 5) {
                val ang = i * 72f + sway
                shader.drawMesh(
                    meshes.capsule, vpMatrix,
                    shader.buildModelMatrix(x, 3.35f, z, rotYDeg = ang, rotXDeg = 56f, sx = 0.55f, sy = 1.9f, sz = 0.18f),
                    grassDarkCol
                )
            }
        } else {
            shader.drawMesh(
                meshes.cylinder, vpMatrix,
                shader.buildModelMatrix(x, 1.1f, z, sx = 0.38f, sy = 2.2f, sz = 0.38f),
                trunkCol
            )
            shader.drawMesh(
                meshes.sphere, vpMatrix,
                shader.buildModelMatrix(x, 2.65f, z, rotZDeg = sway, sx = 2.2f, sy = 2.0f, sz = 2.2f),
                greenPlant
            )
            shader.drawMesh(
                meshes.sphere, vpMatrix,
                shader.buildModelMatrix(x + 0.5f, 2.25f, z + 0.3f, sx = 1.5f, sy = 1.4f, sz = 1.5f),
                grassDarkCol
            )
        }
    }

    private fun drawVehicle3D(vpMatrix: FloatArray, v: VehicleState) {
        val body = GlMath.parseHexToRgba(v.bodyHex)
        val rotY = when {
            v.axisZ && v.dir > 0f -> 0f
            v.axisZ && v.dir < 0f -> 180f
            !v.axisZ && v.dir > 0f -> 90f
            else -> -90f
        }
        val isFerry = v.kind == VehicleKind.FERRY
        val isTram = v.kind == VehicleKind.TRAM
        val length = when {
            isFerry -> 7.4f
            isTram -> 5.2f
            else -> 2.7f
        }
        val width = if (isFerry) 2.5f else 1.45f
        val yBase = if (isFerry) 0.35f else 0.48f

        // Chassis
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(v.x, yBase, v.z, rotYDeg = rotY, sx = width, sy = 0.55f, sz = length),
            body, specular = 0.55f
        )
        // Cabin / glasshouse
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(v.x, yBase + 0.48f, v.z, rotYDeg = rotY, sx = width * 0.84f, sy = 0.48f, sz = length * 0.58f),
            floatArrayOf(0.82f, 0.90f, 0.96f, 1f), specular = 0.85f
        )
        if (!isFerry) {
            for (wx in floatArrayOf(-0.68f, 0.68f)) {
                for (wz in floatArrayOf(-0.85f, 0.85f)) {
                    val rx = if (v.axisZ) wx else wz
                    val rz = if (v.axisZ) wz else wx
                    shader.drawMesh(
                        meshes.cylinder, vpMatrix,
                        shader.buildModelMatrix(v.x + rx, 0.22f, v.z + rz, rotZDeg = if (v.axisZ) 90f else 0f, rotXDeg = if (v.axisZ) 0f else 90f, sx = 0.42f, sy = 0.18f, sz = 0.42f),
                        blackMat, specular = 0.25f
                    )
                }
            }
        }
    }

    fun drawHomeLotAndArchitecture(
        vpMatrix: FloatArray,
        floorStyle: HomeFloorStyle,
        wallStyle: HomeWallStyle,
        walls: List<HomeWallSegment>,
        wallVisibility: WallVisibilityMode,
        isBuildMode: Boolean,
        camX: Float,
        camZ: Float
    ) {
        // Raised foundation slab
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(HOME_LOT_CENTER_X, -0.06f, HOME_LOT_CENTER_Z, sx = HOME_LOT_WIDTH + 0.6f, sy = 0.18f, sz = HOME_LOT_DEPTH + 0.6f),
            sidewalkCol, specular = 0.08f
        )

        val floorA = GlMath.parseHexToRgba(floorStyle.primaryHex)
        val floorB = GlMath.parseHexToRgba(floorStyle.altHex)
        val minX = HOME_LOT_CENTER_X - HOME_LOT_WIDTH * 0.5f
        val minZ = HOME_LOT_CENTER_Z - HOME_LOT_DEPTH * 0.5f

        // 10x8 Floor Tiles (tiled interior + yard border)
        for (gx in 0 until HOME_GRID_COLS) {
            for (gz in 0 until HOME_GRID_ROWS) {
                val (tx, tz) = homeGridToWorld(gx, gz)
                val isYard = gx == 0 || gx == HOME_GRID_COLS - 1 || gz == 0 || gz == HOME_GRID_ROWS - 1
                val tileCol = when {
                    isYard -> if ((gx + gz) % 2 == 0) grassDarkCol else grassCol
                    (gx + gz) % 2 == 0 -> floorA
                    else -> floorB
                }
                val tileSize = if (isBuildMode) HOME_TILE_SIZE * 0.94f else HOME_TILE_SIZE * 0.995f
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(tx, 0.03f, tz, sx = tileSize, sy = 0.04f, sz = tileSize),
                    tileCol, specular = if (isYard) 0.03f else 0.18f
                )
            }
        }

        // 3D Walls, Doors, and Windows with Sims 4 Cutaway
        val wallCol = GlMath.parseHexToRgba(wallStyle.wallHex)
        val trimCol = GlMath.parseHexToRgba(wallStyle.trimHex)
        val camVecX = camX - HOME_LOT_CENTER_X
        val camVecZ = camZ - HOME_LOT_CENTER_Z

        for (w in walls) {
            val (wx, wz) = wallEdgeWorldCenter(w.gridX, w.gridZ, w.orientation)
            val rotY = if (w.orientation == WallOrientation.NORTH) 0f else 90f

            val dot = (wx - HOME_LOT_CENTER_X) * camVecX + (wz - HOME_LOT_CENTER_Z) * camVecZ
            val isFrontFacingCam = dot > 10.5f

            val wallH = when (wallVisibility) {
                WallVisibilityMode.FULL -> 2.75f
                WallVisibilityMode.DOWN -> 0.42f
                WallVisibilityMode.CUTAWAY -> if (isFrontFacingCam) 0.52f else 2.75f
            }

            if (wallH < 0.7f) {
                // Cutaway low wall rim so interior is 100% clear
                val rimCol = if (w.kind == WallKind.DOOR) woodDark else wallCol
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(wx, wallH * 0.5f, wz, rotYDeg = rotY, sx = HOME_TILE_SIZE + 0.10f, sy = wallH, sz = 0.16f),
                    rimCol, specular = 0.12f
                )
                continue
            }

            when (w.kind) {
                WallKind.SOLID -> {
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, wallH * 0.5f, wz, rotYDeg = rotY, sx = HOME_TILE_SIZE + 0.10f, sy = wallH, sz = 0.16f),
                        wallCol, specular = 0.08f
                    )
                    // Baseboard trim
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, 0.12f, wz, rotYDeg = rotY, sx = HOME_TILE_SIZE + 0.12f, sy = 0.18f, sz = 0.19f),
                        trimCol, specular = 0.14f
                    )
                }

                WallKind.DOOR -> {
                    // Left & right pillars + top lintel + wooden door panel
                    val sideW = 0.34f
                    val pillarX = HOME_TILE_SIZE * 0.5f - sideW * 0.5f
                    val dxSign = if (w.orientation == WallOrientation.NORTH) 1f else 0f
                    val dzSign = if (w.orientation == WallOrientation.WEST) 1f else 0f
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx - pillarX * dxSign, wallH * 0.5f, wz - pillarX * dzSign, rotYDeg = rotY, sx = sideW, sy = wallH, sz = 0.16f),
                        wallCol
                    )
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx + pillarX * dxSign, wallH * 0.5f, wz + pillarX * dzSign, rotYDeg = rotY, sx = sideW, sy = wallH, sz = 0.16f),
                        wallCol
                    )
                    // Top header
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, wallH - 0.32f, wz, rotYDeg = rotY, sx = HOME_TILE_SIZE + 0.06f, sy = 0.64f, sz = 0.16f),
                        wallCol
                    )
                    // Wooden Door + brass handle
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, 1.08f, wz, rotYDeg = rotY, sx = 0.94f, sy = 2.10f, sz = 0.09f),
                        woodDark, specular = 0.25f
                    )
                }

                WallKind.WINDOW -> {
                    // Bottom sill wall + top header + side frames + translucent sky glass
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, 0.44f, wz, rotYDeg = rotY, sx = HOME_TILE_SIZE + 0.08f, sy = 0.88f, sz = 0.16f),
                        wallCol
                    )
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, wallH - 0.30f, wz, rotYDeg = rotY, sx = HOME_TILE_SIZE + 0.08f, sy = 0.60f, sz = 0.16f),
                        wallCol
                    )
                    val sideW = 0.30f
                    val pillarX = HOME_TILE_SIZE * 0.5f - sideW * 0.5f
                    val dxSign = if (w.orientation == WallOrientation.NORTH) 1f else 0f
                    val dzSign = if (w.orientation == WallOrientation.WEST) 1f else 0f
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx - pillarX * dxSign, wallH * 0.5f, wz - pillarX * dzSign, rotYDeg = rotY, sx = sideW, sy = wallH, sz = 0.16f),
                        wallCol
                    )
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx + pillarX * dxSign, wallH * 0.5f, wz + pillarX * dzSign, rotYDeg = rotY, sx = sideW, sy = wallH, sz = 0.16f),
                        wallCol
                    )
                    // Glass pane
                    GLES20.glEnable(GLES20.GL_BLEND)
                    GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, 1.50f, wz, rotYDeg = rotY, sx = HOME_TILE_SIZE - 0.58f, sy = 1.24f, sz = 0.05f),
                        glassTint, specular = 0.9f, emission = 0.15f
                    )
                    GLES20.glDisable(GLES20.GL_BLEND)
                }
            }
        }
    }

    fun drawFurnitureItem(
        vpMatrix: FloatArray,
        item: PlacedFurniture,
        isSelected: Boolean,
        isHoveredMove: Boolean,
        timeSec: Float
    ) {
        val (wx, wz) = homeGridToWorld(item.gridX, item.gridZ)
        val rotY = (item.rotationQuarter % 4) * 90f
        val primary = GlMath.parseHexToRgba(item.kind.primaryHex)
        val accent = GlMath.parseHexToRgba(item.kind.accentHex)

        if (isSelected || isHoveredMove) {
            GLES20.glEnable(GLES20.GL_BLEND)
            GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(wx, 0.06f, wz, sx = HOME_TILE_SIZE * 0.92f, sy = 0.04f, sz = HOME_TILE_SIZE * 0.92f),
                selGreen, emission = 0.25f
            )
            GLES20.glDisable(GLES20.GL_BLEND)
        }

        // Helper for rotated local offsets
        val rad = rotY * PI.toFloat() / 180f
        val c = cos(rad)
        val s = sin(rad)
        fun box(lx: Float, ly: Float, lz: Float, sx: Float, sy: Float, sz: Float, col: FloatArray, spec: Float = 0.18f, em: Float = 0f) {
            val ox = wx + lx * c + lz * s
            val oz = wz - lx * s + lz * c
            shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(ox, ly, oz, rotYDeg = rotY, sx = sx, sy = sy, sz = sz), col, spec, em)
        }
        fun cyl(lx: Float, ly: Float, lz: Float, sx: Float, sy: Float, sz: Float, col: FloatArray, spec: Float = 0.22f, em: Float = 0f) {
            val ox = wx + lx * c + lz * s
            val oz = wz - lx * s + lz * c
            shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(ox, ly, oz, rotYDeg = rotY, sx = sx, sy = sy, sz = sz), col, spec, em)
        }

        when (item.kind) {
            FurnitureKind.BED -> {
                box(0f, 0.20f, 0f, 1.38f, 0.28f, 1.48f, woodDark)
                box(0f, 0.62f, -0.66f, 1.38f, 0.72f, 0.12f, woodDark)
                box(0f, 0.42f, 0.08f, 1.24f, 0.22f, 1.22f, accent)
                box(0f, 0.45f, 0.24f, 1.26f, 0.20f, 0.84f, primary)
                box(-0.32f, 0.56f, -0.42f, 0.46f, 0.12f, 0.30f, whiteMat)
                box(0.32f, 0.56f, -0.42f, 0.46f, 0.12f, 0.30f, whiteMat)
            }
            FurnitureKind.CRIB -> {
                box(0f, 0.24f, 0f, 1.05f, 0.18f, 0.85f, woodLight)
                box(0f, 0.36f, 0f, 0.94f, 0.14f, 0.74f, accent)
                box(0f, 0.62f, -0.38f, 1.02f, 0.58f, 0.07f, primary)
                box(0f, 0.62f, 0.38f, 1.02f, 0.58f, 0.07f, primary)
                box(-0.48f, 0.62f, 0f, 0.07f, 0.58f, 0.82f, primary)
                box(0.48f, 0.62f, 0f, 0.07f, 0.58f, 0.82f, primary)
            }
            FurnitureKind.SOFA -> {
                box(0f, 0.24f, 0f, 1.42f, 0.30f, 0.78f, primary)
                box(0f, 0.62f, -0.28f, 1.42f, 0.58f, 0.22f, primary)
                box(-0.62f, 0.48f, 0f, 0.18f, 0.42f, 0.78f, primary)
                box(0.62f, 0.48f, 0f, 0.18f, 0.42f, 0.78f, primary)
                box(-0.42f, 0.46f, 0.04f, 0.28f, 0.22f, 0.24f, accent)
                box(0.42f, 0.46f, 0.04f, 0.28f, 0.22f, 0.24f, accent)
            }
            FurnitureKind.TV_UNIT -> {
                box(0f, 0.26f, 0f, 1.38f, 0.44f, 0.46f, woodDark)
                box(0f, 0.84f, -0.05f, 1.24f, 0.68f, 0.08f, blackMat, spec = 0.65f)
                box(0f, 0.84f, 0.0f, 1.14f, 0.58f, 0.04f, accent, spec = 0.85f, em = 0.35f)
            }
            FurnitureKind.FRIDGE -> {
                box(0f, 0.88f, 0f, 0.86f, 1.72f, 0.78f, primary, spec = 0.45f)
                box(0.32f, 1.18f, 0.41f, 0.05f, 0.42f, 0.05f, accent, spec = 0.7f)
                box(0.32f, 0.52f, 0.41f, 0.05f, 0.36f, 0.05f, accent, spec = 0.7f)
            }
            FurnitureKind.STOVE -> {
                box(0f, 0.46f, 0f, 0.92f, 0.88f, 0.76f, whiteMat, spec = 0.35f)
                box(0f, 0.92f, 0f, 0.94f, 0.06f, 0.78f, blackMat, spec = 0.5f)
                for (bx in floatArrayOf(-0.22f, 0.22f)) {
                    for (bz in floatArrayOf(-0.18f, 0.16f)) {
                        cyl(bx, 0.96f, bz, 0.22f, 0.03f, 0.22f, accent, em = 0.18f)
                    }
                }
                box(0f, 0.44f, 0.39f, 0.72f, 0.48f, 0.04f, blackMat, spec = 0.6f)
            }
            FurnitureKind.DINING_TABLE -> {
                box(0f, 0.76f, 0f, 1.24f, 0.08f, 0.96f, primary)
                for (lx in floatArrayOf(-0.52f, 0.52f)) {
                    for (lz in floatArrayOf(-0.38f, 0.38f)) {
                        box(lx, 0.38f, lz, 0.08f, 0.74f, 0.08f, woodDark)
                    }
                }
                box(0f, 0.46f, -0.58f, 0.44f, 0.08f, 0.42f, accent)
                box(0f, 0.74f, -0.76f, 0.44f, 0.54f, 0.07f, accent)
            }
            FurnitureKind.ESPRESSO -> {
                box(0f, 0.45f, 0f, 0.92f, 0.84f, 0.62f, woodDark)
                box(0f, 1.12f, -0.05f, 0.52f, 0.48f, 0.38f, primary, spec = 0.55f)
                cyl(0.24f, 0.95f, 0.14f, 0.14f, 0.14f, 0.14f, whiteMat)
                box(0f, 1.04f, 0.16f, 0.36f, 0.08f, 0.08f, accent, spec = 0.8f)
            }
            FurnitureKind.SHOWER -> {
                box(0f, 0.10f, 0f, 1.12f, 0.14f, 1.12f, whiteMat, spec = 0.4f)
                cyl(0f, 1.92f, -0.35f, 0.28f, 0.06f, 0.28f, metalCol, spec = 0.8f)
                box(0f, 1.05f, -0.50f, 0.08f, 1.90f, 0.08f, metalCol, spec = 0.8f)
                GLES20.glEnable(GLES20.GL_BLEND)
                GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
                box(-0.54f, 1.08f, 0f, 0.04f, 1.92f, 1.08f, glassTint, spec = 0.9f)
                box(0f, 1.08f, 0.54f, 1.08f, 1.92f, 0.04f, glassTint, spec = 0.9f)
                GLES20.glDisable(GLES20.GL_BLEND)
            }
            FurnitureKind.BATHTUB -> {
                box(0f, 0.30f, 0f, 1.38f, 0.52f, 0.78f, whiteMat, spec = 0.55f)
                box(0f, 0.46f, 0f, 1.20f, 0.22f, 0.60f, accent, spec = 0.8f, em = 0.1f)
                cyl(0.54f, 0.68f, 0f, 0.08f, 0.24f, 0.08f, goldMat, spec = 0.85f)
            }
            FurnitureKind.TOILET -> {
                box(0f, 0.44f, 0f, 0.72f, 0.82f, 0.56f, woodLight)
                box(0f, 0.88f, 0f, 0.76f, 0.08f, 0.60f, whiteMat, spec = 0.5f)
                cyl(0f, 0.95f, 0.02f, 0.42f, 0.10f, 0.34f, whiteMat, spec = 0.6f)
                cyl(0f, 1.04f, -0.22f, 0.06f, 0.18f, 0.06f, metalCol, spec = 0.8f)
            }
            FurnitureKind.DESK -> {
                box(0f, 0.74f, 0f, 1.32f, 0.08f, 0.74f, primary)
                for (lx in floatArrayOf(-0.56f, 0.56f)) {
                    for (lz in floatArrayOf(-0.28f, 0.28f)) {
                        box(lx, 0.36f, lz, 0.08f, 0.72f, 0.08f, woodDark)
                    }
                }
                // Monitor / Laptop + Keyboard + Chair
                box(0f, 1.02f, -0.14f, 0.58f, 0.38f, 0.05f, blackMat, spec = 0.6f)
                box(0f, 1.02f, -0.11f, 0.52f, 0.32f, 0.03f, accent, em = 0.35f)
                box(0f, 0.79f, 0.12f, 0.38f, 0.03f, 0.14f, whiteMat)
                // Chair
                box(0f, 0.44f, 0.54f, 0.44f, 0.08f, 0.42f, woodDark)
                box(0f, 0.72f, 0.72f, 0.44f, 0.52f, 0.07f, woodDark)
            }
            FurnitureKind.BOOKCASE -> {
                box(0f, 0.96f, 0f, 1.24f, 1.88f, 0.42f, primary)
                for (shelf in 0..2) {
                    val sy = 0.45f + shelf * 0.48f
                    box(-0.24f, sy, 0.06f, 0.52f, 0.28f, 0.24f, accent)
                    box(0.26f, sy, 0.06f, 0.44f, 0.26f, 0.24f, floatArrayOf(0.68f, 0.28f, 0.24f, 1f))
                }
            }
            FurnitureKind.EASEL -> {
                box(-0.22f, 0.78f, 0f, 0.07f, 1.56f, 0.07f, primary)
                box(0.22f, 0.78f, 0f, 0.07f, 1.56f, 0.07f, primary)
                box(0f, 1.12f, 0.10f, 0.76f, 0.64f, 0.06f, whiteMat)
                box(0f, 1.12f, 0.14f, 0.64f, 0.52f, 0.03f, accent, em = 0.1f)
            }
            FurnitureKind.PIANO -> {
                box(0f, 0.66f, 0f, 1.38f, 0.54f, 0.96f, primary, spec = 0.65f)
                box(0f, 0.64f, 0.48f, 1.24f, 0.08f, 0.26f, accent)
                for (lx in floatArrayOf(-0.56f, 0.56f)) {
                    for (lz in floatArrayOf(-0.36f, 0.36f)) {
                        box(lx, 0.24f, lz, 0.10f, 0.48f, 0.10f, blackMat)
                    }
                }
            }
            FurnitureKind.PLANT -> {
                cyl(0f, 0.28f, 0f, 0.44f, 0.52f, 0.44f, accent)
                shader.drawMesh(
                    meshes.sphere, vpMatrix,
                    shader.buildModelMatrix(wx, 0.78f, wz, sx = 0.68f, sy = 0.62f, sz = 0.68f),
                    primary
                )
                shader.drawMesh(
                    meshes.sphere, vpMatrix,
                    shader.buildModelMatrix(wx + 0.16f, 0.96f, wz - 0.10f, sx = 0.45f, sy = 0.42f, sz = 0.45f),
                    greenPlant
                )
            }
            FurnitureKind.LAMP -> {
                cyl(0f, 0.06f, 0f, 0.38f, 0.08f, 0.38f, primary, spec = 0.7f)
                cyl(0f, 0.85f, 0f, 0.06f, 1.56f, 0.06f, primary, spec = 0.7f)
                val pulse = 0.55f + sin(timeSec * 2f) * 0.08f
                shader.drawMesh(
                    meshes.cone, vpMatrix,
                    shader.buildModelMatrix(wx, 1.66f, wz, sx = 0.54f, sy = 0.44f, sz = 0.54f),
                    accent, specular = 0.2f, emission = pulse
                )
            }
            FurnitureKind.RUG -> {
                box(0f, 0.055f, 0f, 1.48f, 0.025f, 1.48f, primary, spec = 0.02f)
                box(0f, 0.065f, 0f, 1.12f, 0.025f, 1.12f, accent, spec = 0.02f)
            }
        }
    }
}
