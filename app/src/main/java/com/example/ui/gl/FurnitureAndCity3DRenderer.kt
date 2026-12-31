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
import com.example.data.model.StreetCatState
import com.example.data.model.VehicleKind
import com.example.data.model.VehicleState
import com.example.data.model.WallKind
import com.example.data.model.WallOrientation
import com.example.data.model.WallVisibilityMode
import com.example.data.model.homeGridToWorld
import com.example.data.model.wallEdgeWorldCenter
import kotlin.math.PI
import kotlin.math.abs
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
        cats: List<StreetCatState>,
        timeSec: Float
    ) {
        // Expansive Istanbul peninsula ground terrain (ends cleanly at beach shoreline z = 21.5)
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, -0.30f, -19.5f, sx = 158f, sy = 0.5f, sz = 82f),
            grassCol, specular = 0.02f
        )

        // Distant coastal hills along north horizon (Bosphorus ridge)
        val hills = arrayOf(
            floatArrayOf(-48f, 6.0f, -56f, 40f, 14f, 20f),
            floatArrayOf(-8f, 8.5f, -60f, 52f, 19f, 22f),
            floatArrayOf(38f, 6.5f, -56f, 44f, 15f, 20f)
        )
        for (h in hills) {
            shader.drawMesh(
                meshes.sphere, vpMatrix,
                shader.buildModelMatrix(h[0], h[1] - 3f, h[2], sx = h[3], sy = h[4], sz = h[5]),
                mountainCol, specular = 0.03f
            )
        }

        // Golden beach & Marmara sea south of coastal venues (+Z > 20.5)
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, -0.14f, 22.8f, sx = 160f, sy = 0.25f, sz = 4.6f),
            sandCol, specular = 0.04f
        )
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, -0.35f, 50f, sx = 190f, sy = 0.4f, sz = 52f),
            seaCol, specular = 0.65f
        )

        // Expanded multi-district Istanbul road network
        // 1. Moda–Kadıköy Sahil Caddesi (z = 10.6)
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, -0.02f, 10.6f, sx = 128f, sy = 0.08f, sz = 4.6f),
            roadCol, specular = 0.12f
        )
        // 2. Cağaloğlu–Babıâli–Karaköy Bulvarı (z = -10.8)
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, -0.02f, -10.8f, sx = 128f, sy = 0.08f, sz = 4.2f),
            roadCol, specular = 0.12f
        )
        // 3. İstiklal / Pera – Boğaz Üst Bulvarı (z = -24.5)
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, -0.02f, -24.5f, sx = 128f, sy = 0.08f, sz = 4.0f),
            roadCol, specular = 0.12f
        )
        // Cross avenues linking all districts north-south (strictly outside home lot & buildings, ending at Sahil Caddesi z=12.9)
        for (ax in floatArrayOf(-45.5f, -11.4f, 11.4f, 35.8f)) {
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(ax, -0.02f, -10.8f, sx = 3.8f, sy = 0.08f, sz = 47.4f),
                roadCol, specular = 0.12f
            )
        }

        // Sidewalks around home lot & districts
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, 0.01f, 8.0f, sx = 22f, sy = 0.09f, sz = 1.4f),
            sidewalkCol, specular = 0.05f
        )
        // Tramway steel tracks along Moda Sahil Caddesi (z = 10.6)
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, 0.022f, 11.45f, sx = 124f, sy = 0.02f, sz = 0.08f),
            metalCol, specular = 0.6f
        )
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, 0.022f, 11.95f, sx = 124f, sy = 0.02f, sz = 0.08f),
            metalCol, specular = 0.6f
        )

        // Dashed center stripes along main front street & Pera avenue
        for (i in -11..11) {
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(i * 5.0f, 0.025f, 10.0f, sx = 2.0f, sy = 0.02f, sz = 0.16f),
                roadLineCol, specular = 0.1f
            )
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(i * 5.0f, 0.025f, -24.5f, sx = 2.0f, sy = 0.02f, sz = 0.16f),
                roadLineCol, specular = 0.1f
            )
        }

        // Iconic Galata Tower landmark in the Beyoğlu / Karaköy skyline
        drawGalataTower(vpMatrix, -1.5f, -34.0f, timeSec)

        // District 3D Buildings, Tea Garden, Bookstore & 5 Publishing Houses
        for (venue in DistrictVenue.entries) {
            drawVenueBuilding(vpMatrix, venue, timeSec)
        }

        // Neighborhood Palm, Plane & Park Trees across Istanbul (kept clear of roads & buildings)
        val treeSpots = arrayOf(
            -8.8f to 7.6f, 8.8f to 7.6f, -14.8f to 7.8f, 14.8f to 7.8f,
            -23.6f to 16.5f, -13.6f to 17.5f, 13.6f to 17.5f, -23.0f to -13.5f,
            23.4f to -13.5f, -6.8f to -8.0f, 6.8f to -8.0f, -35.5f to 16.8f,
            34.8f to 16.8f, -14.5f to -28.0f, 12.0f to -28.5f, -34.5f to -28.5f,
            34.5f to -28.5f, -49.2f to -13.0f, 40.5f to -13.0f
        )
        for ((idx, pos) in treeSpots.withIndex()) {
            drawTree(vpMatrix, pos.first, pos.second, isPalm = idx % 3 == 0, sway = sin(timeSec * 1.3f + idx) * 2.2f)
        }

        // Animated 3D Cars, Taxis, Historic Tram & Bosphorus Ferries
        for (v in vehicles) {
            drawVehicle3D(vpMatrix, v)
        }

        // Animated 3D Istanbul Street Cats
        for (cat in cats) {
            drawStreetCat(vpMatrix, cat, timeSec)
        }
    }

    private fun drawGalataTower(vpMatrix: FloatArray, x: Float, z: Float, timeSec: Float) {
        val stoneCol = floatArrayOf(0.76f, 0.72f, 0.64f, 1f)
        val stoneDark = floatArrayOf(0.58f, 0.54f, 0.48f, 1f)
        val slateRoof = floatArrayOf(0.28f, 0.34f, 0.38f, 1f)
        // Base plinth
        shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(x, 1.2f, z, sx = 6.2f, sy = 2.4f, sz = 6.2f), stoneDark, specular = 0.08f)
        // Main tall cylindrical tower
        shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(x, 9.8f, z, sx = 5.1f, sy = 15.2f, sz = 5.1f), stoneCol, specular = 0.1f)
        // Observation balcony ring
        shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(x, 17.6f, z, sx = 6.0f, sy = 0.7f, sz = 6.0f), stoneDark, specular = 0.15f)
        // Upper lantern gallery with warm glow
        shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(x, 19.2f, z, sx = 4.6f, sy = 2.6f, sz = 4.6f), floatArrayOf(0.95f, 0.85f, 0.58f, 1f), specular = 0.3f, emission = 0.32f)
        // Conical copper/slate spire
        shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(x, 24.4f, z, sx = 5.3f, sy = 7.8f, sz = 5.3f), slateRoof, specular = 0.35f)
        // Golden finial tip
        val glow = 0.4f + sin(timeSec * 2.1f) * 0.15f
        shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(x, 28.6f, z, sx = 0.65f, sy = 0.65f, sz = 0.65f), goldMat, specular = 0.85f, emission = glow)
    }

    private fun drawStreetCat(vpMatrix: FloatArray, cat: StreetCatState, timeSec: Float) {
        val fur = GlMath.parseHexToRgba(cat.coatHex)
        val earCol = GlMath.shadeRgba(fur, 0.85f)
        val rotDeg = (cat.facing * 180f / PI.toFloat())
        val isPurring = System.currentTimeMillis() < cat.purringUntilMs
        val bob = if (isPurring) abs(sin(timeSec * 12f)) * 0.05f else abs(sin(timeSec * 4.5f + cat.homeX)) * 0.02f
        val c = cos(cat.facing)
        val s = sin(cat.facing)

        // Body
        shader.drawMesh(meshes.capsule, vpMatrix, shader.buildModelMatrix(cat.posX, 0.22f + bob, cat.posZ, rotYDeg = rotDeg, rotXDeg = 90f, sx = 0.24f, sy = 0.42f, sz = 0.20f), fur, specular = 0.1f)
        // Head
        val hx = cat.posX + s * 0.26f
        val hz = cat.posZ + c * 0.26f
        shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(hx, 0.34f + bob, hz, sx = 0.22f, sy = 0.20f, sz = 0.22f), fur, specular = 0.1f)
        // Ears
        val rx = c * 0.08f
        val rz = -s * 0.08f
        shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(hx + rx, 0.45f + bob, hz + rz, sx = 0.07f, sy = 0.10f, sz = 0.07f), earCol)
        shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(hx - rx, 0.45f + bob, hz - rz, sx = 0.07f, sy = 0.10f, sz = 0.07f), earCol)
        // Animated upright tail
        val tx = cat.posX - s * 0.24f
        val tz = cat.posZ - c * 0.24f
        val wag = sin(timeSec * if (isPurring) 10f else 3.2f) * 24f
        shader.drawMesh(meshes.capsule, vpMatrix, shader.buildModelMatrix(tx, 0.36f + bob, tz, rotYDeg = rotDeg, rotZDeg = wag, sx = 0.055f, sy = 0.28f, sz = 0.055f), fur)
    }

    private fun drawVenueBuilding(vpMatrix: FloatArray, venue: DistrictVenue, timeSec: Float) {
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

        if (venue == DistrictVenue.TEA_GARDEN) {
            // Raised timber seaside deck
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(venue.x, 0.08f, venue.z, sx = venue.width, sy = 0.16f, sz = venue.depth),
                woodLight, specular = 0.08f
            )
            // Brass tea samovar kiosk in center
            shader.drawMesh(
                meshes.cylinder, vpMatrix,
                shader.buildModelMatrix(venue.x, 0.85f, venue.z - 1.4f, sx = 1.2f, sy = 1.4f, sz = 1.2f),
                goldMat, specular = 0.75f, emission = 0.15f + sin(timeSec * 2.5f) * 0.06f
            )
            // Classic Istanbul umbrellas & round tea tables
            for (tx in floatArrayOf(-2.4f, 0f, 2.4f)) {
                val tz = if (tx == 0f) 1.1f else 0.7f
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(venue.x + tx, 0.48f, venue.z + tz, sx = 0.95f, sy = 0.75f, sz = 0.95f), whiteMat)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(venue.x + tx, 1.35f, venue.z + tz, sx = 0.09f, sy = 1.9f, sz = 0.09f), woodDark)
                shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(venue.x + tx, 2.45f, venue.z + tz, sx = 2.2f, sy = 0.75f, sz = 2.2f), if (tx < 0f) roof else floatArrayOf(0.75f, 0.25f, 0.22f, 1f))
            }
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

        // Main commercial / publishing house building volume
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(venue.x, venue.height * 0.5f, venue.z, sx = venue.width, sy = venue.height, sz = venue.depth),
            wall, specular = 0.15f
        )
        // Cornice & roof parapet
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(venue.x, venue.height + 0.28f, venue.z, sx = venue.width + 0.55f, sy = 0.56f, sz = venue.depth + 0.55f),
            roof, specular = 0.24f
        )
        // Publishing house rooftop brass emblem sign bar
        if (venue.isPublisher) {
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(venue.x, venue.height + 0.95f, venue.z + venue.depth * 0.42f, sx = venue.width * 0.72f, sy = 0.75f, sz = 0.24f),
                roof, specular = 0.4f, emission = 0.12f
            )
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(venue.x, venue.height + 0.95f, venue.z + venue.depth * 0.44f, sx = venue.width * 0.62f, sy = 0.22f, sz = 0.26f),
                goldMat, specular = 0.85f, emission = 0.28f
            )
        }
        // Entrance door & awning canopy on front face (+Z)
        val frontZ = venue.z + venue.depth * 0.5f + 0.05f
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(venue.x, 1.15f, frontZ, sx = 1.6f, sy = 2.3f, sz = 0.12f),
            woodDark, specular = 0.28f
        )
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(venue.x, 2.55f, frontZ + 0.55f, rotXDeg = 14f, sx = if (venue.isPublisher) 4.2f else 3.2f, sy = 0.16f, sz = 1.35f),
            roof, specular = 0.22f
        )
        // Multi-story lit windows
        val floors = (venue.height / 2.5f).toInt().coerceIn(1, 4)
        for (fl in 0 until floors) {
            val wy = 1.6f + fl * 2.4f
            if (wy < venue.height - 0.8f) {
                for (wx in floatArrayOf(-2.4f, 0f, 2.4f)) {
                    if (fl == 0 && wx == 0f) continue
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(venue.x + wx, wy, frontZ, sx = 1.35f, sy = 1.15f, sz = 0.08f),
                        if (venue.isPublisher) floatArrayOf(0.98f, 0.90f, 0.72f, 1f) else floatArrayOf(0.84f, 0.92f, 0.96f, 1f),
                        specular = 0.75f,
                        emission = if (venue.isPublisher) 0.30f else 0.20f
                    )
                }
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
        if (isFerry) {
            // Iconic Bosphorus Ferry upper deck & yellow funnel
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(v.x, yBase + 0.92f, v.z, rotYDeg = rotY, sx = width * 0.72f, sy = 0.36f, sz = length * 0.46f),
                whiteMat, specular = 0.45f
            )
            shader.drawMesh(
                meshes.cylinder, vpMatrix,
                shader.buildModelMatrix(v.x, yBase + 1.45f, v.z, sx = 0.65f, sy = 0.9f, sz = 0.65f),
                roadLineCol, specular = 0.3f
            )
        } else if (isTram) {
            // Nostalgic red Kadıköy–Moda tram pantograph & cream stripe
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(v.x, yBase + 0.22f, v.z, rotYDeg = rotY, sx = width + 0.04f, sy = 0.14f, sz = length + 0.04f),
                whiteMat, specular = 0.3f
            )
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(v.x, yBase + 1.05f, v.z, rotYDeg = rotY, sx = 0.14f, sy = 0.55f, sz = 0.65f),
                metalCol, specular = 0.8f
            )
        }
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
