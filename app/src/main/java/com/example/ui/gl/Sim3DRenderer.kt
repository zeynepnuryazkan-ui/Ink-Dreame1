package com.example.ui.gl

import android.opengl.Matrix
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

data class SimAppearanceParams(
    val skinTone: String = "#E8BFA0",
    val hairStyle: String = "WAVY",
    val hairColor: String = "#3B281E",
    val eyeColor: String = "#3B2D22",
    val outfitStyle: String = "TRENCH",
    val outfitColor: String = "#A84A35",
    val glassesOn: Boolean = false,
    val bodyHeight: Float = 1.0f,
    val bodyBuild: Float = 1.0f,
    val shoulderWidth: Float = 1.0f,
    val faceRoundness: Float = 1.0f
)

class Sim3DRenderer(
    private val shader: GlShaderProgram,
    private val meshes: MeshLibrary
) {
    private val rootMat = FloatArray(16)
    private val partMat = FloatArray(16)
    private val subMat = FloatArray(16)
    private val headMat = FloatArray(16)
    private val limbMat = FloatArray(16)
    private val forearmMat = FloatArray(16)

    private val darkShoeCol = floatArrayOf(0.14f, 0.14f, 0.16f, 1f)
    private val whiteCol = floatArrayOf(0.96f, 0.96f, 0.97f, 1f)
    private val pupilCol = floatArrayOf(0.06f, 0.06f, 0.08f, 1f)
    private val lipCol = floatArrayOf(0.76f, 0.42f, 0.42f, 1f)
    private val brassCol = floatArrayOf(0.84f, 0.68f, 0.34f, 1f)
    private val pantsCol = floatArrayOf(0.18f, 0.22f, 0.28f, 1f)
    private val sportPantsCol = floatArrayOf(0.15f, 0.17f, 0.20f, 1f)
    private val shadowCol = floatArrayOf(0.05f, 0.07f, 0.10f, 0.32f)

    fun drawSim(
        vpMatrix: FloatArray,
        x: Float,
        y: Float,
        z: Float,
        facingRad: Float,
        appearance: SimAppearanceParams,
        walkPhase: Float,
        isMoving: Boolean,
        isRunning: Boolean,
        isSeated: Boolean,
        isSleeping: Boolean,
        isTalking: Boolean,
        timeSec: Float,
        plumbobColorHex: String? = null
    ) {
        val skin = GlMath.parseHexToRgba(appearance.skinTone, 1f, 0xFFE8BFA0.toInt())
        val hair = GlMath.parseHexToRgba(appearance.hairColor, 1f, 0xFF3B281E.toInt())
        val eye = GlMath.parseHexToRgba(appearance.eyeColor, 1f, 0xFF3B2D22.toInt())
        val outfit = GlMath.parseHexToRgba(appearance.outfitColor, 1f, 0xFFA84A35.toInt())
        val outfitDark = GlMath.shadeRgba(outfit, 0.72f)
        val outfitLight = GlMath.shadeRgba(outfit, 1.18f)
        val skinShadow = GlMath.shadeRgba(skin, 0.88f)
        val trousers = if (appearance.outfitStyle == "SPORT") sportPantsCol else pantsCol

        val hScale = appearance.bodyHeight.coerceIn(0.64f, 1.16f)
        val build = appearance.bodyBuild.coerceIn(0.80f, 1.28f)
        val shW = appearance.shoulderWidth.coerceIn(0.85f, 1.25f)
        val faceR = appearance.faceRoundness.coerceIn(0.85f, 1.20f)

        // Subtle shadow circle beneath feet
        if (!isSleeping) {
            Matrix.setIdentityM(rootMat, 0)
            Matrix.translateM(rootMat, 0, x, y + 0.02f, z)
            Matrix.scaleM(rootMat, 0, 0.56f * build, 0.02f, 0.56f * build)
            shader.drawMesh(meshes.cylinder, vpMatrix, rootMat, shadowCol, specular = 0f)
        }

        val facingDeg = (facingRad * 180f / PI.toFloat())
        val strideAmp = when {
            !isMoving || isSeated || isSleeping -> 0f
            isRunning -> 48f
            else -> 32f
        }
        val bobY = if (isMoving && !isSeated && !isSleeping) abs(sin(walkPhase)) * (if (isRunning) 0.07f else 0.035f) else 0f
        val breath = sin(timeSec * 2.4f) * 0.012f

        Matrix.setIdentityM(rootMat, 0)
        if (isSleeping) {
            Matrix.translateM(rootMat, 0, x, y + 0.48f, z)
            Matrix.rotateM(rootMat, 0, facingDeg, 0f, 1f, 0f)
            Matrix.rotateM(rootMat, 0, -90f, 1f, 0f, 0f)
        } else {
            val seatDrop = if (isSeated) -0.34f else 0f
            Matrix.translateM(rootMat, 0, x, y + bobY + seatDrop, z)
            Matrix.rotateM(rootMat, 0, facingDeg, 0f, 1f, 0f)
        }
        Matrix.scaleM(rootMat, 0, 1f, hScale, 1f)

        // --- LEGS (Hip pivot at y = 0.86) ---
        val hipY = 0.86f
        val hipSpacing = 0.105f * build
        val legSwingL = if (isSeated) -84f else sin(walkPhase) * strideAmp
        val legSwingR = if (isSeated) -84f else -sin(walkPhase) * strideAmp
        val kneeBendL = if (isSeated) 84f else if (isMoving) (cos(walkPhase) * 24f + 22f).coerceAtLeast(4f) else 2f
        val kneeBendR = if (isSeated) 84f else if (isMoving) (-cos(walkPhase) * 24f + 22f).coerceAtLeast(4f) else 2f

        drawLeg(vpMatrix, -hipSpacing, hipY, legSwingL, kneeBendL, build, trousers, darkShoeCol, appearance.outfitStyle == "SPORT", whiteCol)
        drawLeg(vpMatrix, hipSpacing, hipY, legSwingR, kneeBendR, build, trousers, darkShoeCol, appearance.outfitStyle == "SPORT", whiteCol)

        // --- PELVIS & TORSO ---
        // Pelvis
        Matrix.translateM(partMat, 0, rootMat, 0, 0f, 0.88f, 0f)
        Matrix.scaleM(partMat, 0, 0.34f * build, 0.17f, 0.22f * build)
        shader.drawMesh(meshes.capsule, vpMatrix, partMat, trousers, specular = 0.12f)

        // Tapered Torso / Waist + Ribcage
        val torsoTilt = if (isRunning && isMoving) 8f else if (isSeated) 4f else 0f
        Matrix.translateM(subMat, 0, rootMat, 0, 0f, 1.18f + breath, 0f)
        if (torsoTilt != 0f) Matrix.rotateM(subMat, 0, torsoTilt, 1f, 0f, 0f)

        // Main Torso
        copyMat(partMat, subMat)
        Matrix.scaleM(partMat, 0, 0.38f * build * shW, 0.46f, 0.23f * build)
        shader.drawMesh(meshes.torsoMesh, vpMatrix, partMat, outfit, specular = 0.18f)

        // Outfit Detail Layer (Lapels, Trench Coat Skirt, Sweater Collar, Sport Stripe)
        when (appearance.outfitStyle) {
            "TRENCH" -> {
                // Trench lower coat flare
                Matrix.translateM(partMat, 0, rootMat, 0, 0f, 0.83f, 0f)
                Matrix.scaleM(partMat, 0, 0.41f * build, 0.30f, 0.26f * build)
                shader.drawMesh(meshes.torsoMesh, vpMatrix, partMat, outfitDark, specular = 0.14f)
                // Belt
                Matrix.translateM(partMat, 0, subMat, 0, 0f, -0.17f, 0f)
                Matrix.scaleM(partMat, 0, 0.37f * build, 0.055f, 0.24f * build)
                shader.drawMesh(meshes.cylinder, vpMatrix, partMat, darkShoeCol, specular = 0.3f)
            }
            "BLAZER" -> {
                // Crisp inner shirt V-panel + blazer lapels
                Matrix.translateM(partMat, 0, subMat, 0, 0f, 0.08f, 0.105f * build)
                Matrix.scaleM(partMat, 0, 0.11f * build, 0.24f, 0.04f)
                shader.drawMesh(meshes.cube, vpMatrix, partMat, whiteCol, specular = 0.1f)
            }
            "SWEATER" -> {
                // Chunky turtleneck collar
                Matrix.translateM(partMat, 0, subMat, 0, 0f, 0.23f, 0f)
                Matrix.scaleM(partMat, 0, 0.16f, 0.07f, 0.16f)
                shader.drawMesh(meshes.cylinder, vpMatrix, partMat, outfitLight, specular = 0.08f)
            }
            "SPORT" -> {
                // Chest athletic stripe
                Matrix.translateM(partMat, 0, subMat, 0, 0f, 0.03f, 0.11f * build)
                Matrix.scaleM(partMat, 0, 0.35f * build * shW, 0.06f, 0.03f)
                shader.drawMesh(meshes.cube, vpMatrix, partMat, whiteCol, specular = 0.15f)
            }
        }

        // --- ARMS (Shoulder pivot at y = 1.37) ---
        val shoulderX = 0.235f * build * shW
        val shoulderY = 1.36f + breath
        val armSwingL = when {
            isSeated -> -38f
            isTalking -> -28f + sin(timeSec * 6.5f) * 18f
            isMoving -> -sin(walkPhase) * strideAmp * 0.85f
            else -> 4f
        }
        val armSwingR = when {
            isSeated -> -38f
            isTalking -> -22f + cos(timeSec * 5.8f) * 16f
            isMoving -> sin(walkPhase) * strideAmp * 0.85f
            else -> 4f
        }
        val elbowBendL = if (isSeated) -52f else if (isTalking) -42f else if (isRunning && isMoving) -48f else -14f
        val elbowBendR = if (isSeated) -52f else if (isTalking) -38f else if (isRunning && isMoving) -48f else -14f

        drawArm(vpMatrix, -shoulderX, shoulderY, armSwingL, elbowBendL, -7f, build, outfit, outfitDark, skin)
        drawArm(vpMatrix, shoulderX, shoulderY, armSwingR, elbowBendR, 7f, build, outfit, outfitDark, skin)

        // --- NECK & ANATOMICAL HEAD ---
        Matrix.translateM(partMat, 0, rootMat, 0, 0f, 1.44f + breath, 0f)
        Matrix.scaleM(partMat, 0, 0.11f * build, 0.11f, 0.11f * build)
        shader.drawMesh(meshes.cylinder, vpMatrix, partMat, skinShadow, specular = 0.14f)

        val headBobRot = if (isTalking) sin(timeSec * 5f) * 5f else sin(timeSec * 1.4f) * 1.5f
        Matrix.translateM(headMat, 0, rootMat, 0, 0f, 1.61f + breath, 0f)
        Matrix.rotateM(headMat, 0, headBobRot, 0f, 1f, 0f)

        // Cranium
        copyMat(partMat, headMat)
        Matrix.scaleM(partMat, 0, 0.255f * faceR, 0.295f, 0.265f)
        shader.drawMesh(meshes.sphere, vpMatrix, partMat, skin, specular = 0.18f)

        // Jaw / Chin contour
        Matrix.translateM(partMat, 0, headMat, 0, 0f, -0.085f, 0.03f)
        Matrix.scaleM(partMat, 0, 0.175f * faceR, 0.135f, 0.185f)
        shader.drawMesh(meshes.sphere, vpMatrix, partMat, skin, specular = 0.16f)

        // Ears
        for (side in floatArrayOf(-1f, 1f)) {
            Matrix.translateM(partMat, 0, headMat, 0, side * 0.128f * faceR, -0.005f, -0.01f)
            Matrix.scaleM(partMat, 0, 0.042f, 0.068f, 0.035f)
            shader.drawMesh(meshes.sphere, vpMatrix, partMat, skinShadow, specular = 0.1f)
        }

        // Nose bridge + tip
        Matrix.translateM(partMat, 0, headMat, 0, 0f, -0.015f, 0.132f)
        Matrix.rotateM(partMat, 0, -14f, 1f, 0f, 0f)
        Matrix.scaleM(partMat, 0, 0.032f, 0.062f, 0.042f)
        shader.drawMesh(meshes.capsule, vpMatrix, partMat, skinShadow, specular = 0.2f)

        // Eyes (Sclera + Colored Iris + Dark Pupil + Eyebrows)
        val eyeX = 0.052f * faceR
        val eyeY = 0.022f
        val eyeZ = 0.114f
        for (side in floatArrayOf(-1f, 1f)) {
            // Sclera
            Matrix.translateM(partMat, 0, headMat, 0, side * eyeX, eyeY, eyeZ)
            Matrix.scaleM(partMat, 0, 0.042f, 0.034f, 0.026f)
            shader.drawMesh(meshes.sphere, vpMatrix, partMat, whiteCol, specular = 0.35f)
            // Iris
            Matrix.translateM(partMat, 0, headMat, 0, side * eyeX, eyeY, eyeZ + 0.010f)
            Matrix.scaleM(partMat, 0, 0.024f, 0.025f, 0.014f)
            shader.drawMesh(meshes.sphere, vpMatrix, partMat, eye, specular = 0.55f)
            // Pupil
            Matrix.translateM(partMat, 0, headMat, 0, side * eyeX, eyeY, eyeZ + 0.015f)
            Matrix.scaleM(partMat, 0, 0.012f, 0.013f, 0.010f)
            shader.drawMesh(meshes.sphere, vpMatrix, partMat, pupilCol, specular = 0.8f)
            // Eyebrow
            Matrix.translateM(partMat, 0, headMat, 0, side * eyeX, eyeY + 0.034f, eyeZ + 0.005f)
            Matrix.rotateM(partMat, 0, side * -6f, 0f, 0f, 1f)
            Matrix.scaleM(partMat, 0, 0.048f, 0.012f, 0.016f)
            shader.drawMesh(meshes.cube, vpMatrix, partMat, hair, specular = 0.05f)
        }

        // Mouth / Smile
        val mouthH = if (isTalking) 0.018f + abs(sin(timeSec * 12f)) * 0.016f else 0.014f
        Matrix.translateM(partMat, 0, headMat, 0, 0f, -0.072f, 0.114f)
        Matrix.scaleM(partMat, 0, 0.062f, mouthH, 0.018f)
        shader.drawMesh(meshes.capsule, vpMatrix, partMat, lipCol, specular = 0.25f)

        // Optional Brass Literary Glasses
        if (appearance.glassesOn) {
            for (side in floatArrayOf(-1f, 1f)) {
                Matrix.translateM(partMat, 0, headMat, 0, side * eyeX, eyeY, eyeZ + 0.025f)
                Matrix.rotateM(partMat, 0, 90f, 1f, 0f, 0f)
                Matrix.scaleM(partMat, 0, 0.058f, 0.016f, 0.052f)
                shader.drawMesh(meshes.ring, vpMatrix, partMat, brassCol, specular = 0.75f)
            }
            // Bridge
            Matrix.translateM(partMat, 0, headMat, 0, 0f, eyeY + 0.005f, eyeZ + 0.026f)
            Matrix.scaleM(partMat, 0, 0.042f, 0.009f, 0.009f)
            shader.drawMesh(meshes.cube, vpMatrix, partMat, brassCol, specular = 0.7f)
        }

        // --- 6 SCULPTED 3D HAIRSTYLES ---
        drawHairstyle(vpMatrix, appearance.hairStyle, hair, faceR)

        // --- FLOATING 3D SIMS PLUMBOB ---
        if (!plumbobColorHex.isNullOrBlank()) {
            val plumbobCol = GlMath.parseHexToRgba(plumbobColorHex, 0.92f, 0xFF56C24A.toInt())
            val floatY = 1.98f * hScale + sin(timeSec * 3.0f) * 0.055f
            Matrix.setIdentityM(partMat, 0)
            Matrix.translateM(partMat, 0, x, y + floatY, z)
            Matrix.rotateM(partMat, 0, timeSec * 72f, 0f, 1f, 0f)
            Matrix.scaleM(partMat, 0, 0.24f, 0.34f, 0.24f)
            shader.drawMesh(meshes.octahedron, vpMatrix, partMat, plumbobCol, specular = 0.9f, emission = 0.35f)
        }
    }

    private fun drawLeg(
        vpMatrix: FloatArray,
        offsetX: Float,
        hipY: Float,
        swingXDeg: Float,
        kneeBendDeg: Float,
        build: Float,
        trousersCol: FloatArray,
        shoeCol: FloatArray,
        isSportShoe: Boolean,
        whiteCol: FloatArray
    ) {
        Matrix.translateM(limbMat, 0, rootMat, 0, offsetX, hipY, 0f)
        Matrix.rotateM(limbMat, 0, swingXDeg, 1f, 0f, 0f)

        // Thigh (length 0.40)
        Matrix.translateM(partMat, 0, limbMat, 0, 0f, -0.20f, 0f)
        Matrix.scaleM(partMat, 0, 0.145f * build, 0.41f, 0.145f * build)
        shader.drawMesh(meshes.limbTapered, vpMatrix, partMat, trousersCol, specular = 0.10f)

        // Knee joint
        Matrix.translateM(forearmMat, 0, limbMat, 0, 0f, -0.40f, 0f)
        copyMat(partMat, forearmMat)
        Matrix.scaleM(partMat, 0, 0.11f * build, 0.11f, 0.11f * build)
        shader.drawMesh(meshes.sphere, vpMatrix, partMat, trousersCol, specular = 0.10f)

        // Calf (length 0.39)
        Matrix.rotateM(forearmMat, 0, kneeBendDeg, 1f, 0f, 0f)
        Matrix.translateM(partMat, 0, forearmMat, 0, 0f, -0.20f, 0f)
        Matrix.scaleM(partMat, 0, 0.118f * build, 0.40f, 0.118f * build)
        shader.drawMesh(meshes.limbTapered, vpMatrix, partMat, trousersCol, specular = 0.10f)

        // Shoe (ankle at -0.40 from knee)
        Matrix.translateM(partMat, 0, forearmMat, 0, 0f, -0.42f, 0.042f)
        Matrix.scaleM(partMat, 0, 0.115f * build, 0.085f, 0.21f)
        shader.drawMesh(meshes.capsule, vpMatrix, partMat, if (isSportShoe) whiteCol else shoeCol, specular = 0.26f)
    }

    private fun drawArm(
        vpMatrix: FloatArray,
        offsetX: Float,
        shoulderY: Float,
        swingXDeg: Float,
        elbowDeg: Float,
        outZDeg: Float,
        build: Float,
        sleeveCol: FloatArray,
        cuffCol: FloatArray,
        skinCol: FloatArray
    ) {
        Matrix.translateM(limbMat, 0, rootMat, 0, offsetX, shoulderY, 0f)
        Matrix.rotateM(limbMat, 0, outZDeg, 0f, 0f, 1f)
        Matrix.rotateM(limbMat, 0, swingXDeg, 1f, 0f, 0f)

        // Shoulder cap
        copyMat(partMat, limbMat)
        Matrix.scaleM(partMat, 0, 0.118f * build, 0.118f, 0.118f * build)
        shader.drawMesh(meshes.sphere, vpMatrix, partMat, sleeveCol, specular = 0.14f)

        // Upper arm (length 0.28)
        Matrix.translateM(partMat, 0, limbMat, 0, 0f, -0.14f, 0f)
        Matrix.scaleM(partMat, 0, 0.104f * build, 0.29f, 0.104f * build)
        shader.drawMesh(meshes.limbTapered, vpMatrix, partMat, sleeveCol, specular = 0.14f)

        // Elbow pivot
        Matrix.translateM(forearmMat, 0, limbMat, 0, 0f, -0.28f, 0f)
        Matrix.rotateM(forearmMat, 0, elbowDeg, 1f, 0f, 0f)

        // Forearm (length 0.26)
        Matrix.translateM(partMat, 0, forearmMat, 0, 0f, -0.13f, 0f)
        Matrix.scaleM(partMat, 0, 0.088f * build, 0.27f, 0.088f * build)
        shader.drawMesh(meshes.limbTapered, vpMatrix, partMat, cuffCol, specular = 0.14f)

        // Hand
        Matrix.translateM(partMat, 0, forearmMat, 0, 0f, -0.28f, 0.01f)
        Matrix.scaleM(partMat, 0, 0.075f * build, 0.092f, 0.068f)
        shader.drawMesh(meshes.sphere, vpMatrix, partMat, skinCol, specular = 0.16f)
    }

    private fun drawHairstyle(
        vpMatrix: FloatArray,
        style: String,
        hair: FloatArray,
        faceR: Float
    ) {
        val hairDark = GlMath.shadeRgba(hair, 0.85f)
        // Base scalp cap
        Matrix.translateM(partMat, 0, headMat, 0, 0f, 0.055f, -0.018f)
        Matrix.scaleM(partMat, 0, 0.272f * faceR, 0.25f, 0.276f)
        shader.drawMesh(meshes.sphere, vpMatrix, partMat, hair, specular = 0.22f)

        when (style) {
            "SHORT" -> {
                Matrix.translateM(partMat, 0, headMat, 0, 0f, 0.12f, 0.04f)
                Matrix.scaleM(partMat, 0, 0.20f * faceR, 0.11f, 0.18f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, hairDark, specular = 0.22f)
            }
            "LONG" -> {
                // Back curtain down past shoulders
                Matrix.translateM(partMat, 0, headMat, 0, 0f, -0.15f, -0.09f)
                Matrix.scaleM(partMat, 0, 0.27f * faceR, 0.36f, 0.15f)
                shader.drawMesh(meshes.capsule, vpMatrix, partMat, hair, specular = 0.22f)
                // Side locks
                for (side in floatArrayOf(-1f, 1f)) {
                    Matrix.translateM(partMat, 0, headMat, 0, side * 0.115f * faceR, -0.09f, 0.02f)
                    Matrix.scaleM(partMat, 0, 0.075f, 0.24f, 0.095f)
                    shader.drawMesh(meshes.capsule, vpMatrix, partMat, hairDark, specular = 0.2f)
                }
            }
            "BUN" -> {
                Matrix.translateM(partMat, 0, headMat, 0, 0f, 0.16f, -0.10f)
                Matrix.scaleM(partMat, 0, 0.15f, 0.14f, 0.15f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, hairDark, specular = 0.24f)
            }
            "CURLY" -> {
                val offsets = arrayOf(
                    floatArrayOf(-0.11f, 0.09f, 0.02f),
                    floatArrayOf(0.11f, 0.09f, 0.02f),
                    floatArrayOf(-0.13f, -0.01f, -0.04f),
                    floatArrayOf(0.13f, -0.01f, -0.04f),
                    floatArrayOf(0f, 0.15f, 0.01f),
                    floatArrayOf(0f, 0.06f, -0.12f),
                    floatArrayOf(-0.08f, -0.04f, -0.11f),
                    floatArrayOf(0.08f, -0.04f, -0.11f)
                )
                for (o in offsets) {
                    Matrix.translateM(partMat, 0, headMat, 0, o[0] * faceR, o[1], o[2])
                    Matrix.scaleM(partMat, 0, 0.13f, 0.13f, 0.13f)
                    shader.drawMesh(meshes.sphere, vpMatrix, partMat, hair, specular = 0.18f)
                }
            }
            "PONYTAIL" -> {
                Matrix.translateM(partMat, 0, headMat, 0, 0f, 0.02f, -0.14f)
                Matrix.rotateM(partMat, 0, 26f, 1f, 0f, 0f)
                Matrix.scaleM(partMat, 0, 0.10f, 0.26f, 0.10f)
                shader.drawMesh(meshes.limbTapered, vpMatrix, partMat, hairDark, specular = 0.22f)
            }
            else -> {
                // WAVY: fuller side + back waves
                Matrix.translateM(partMat, 0, headMat, 0, 0f, -0.06f, -0.09f)
                Matrix.scaleM(partMat, 0, 0.28f * faceR, 0.23f, 0.16f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, hair, specular = 0.22f)
                for (side in floatArrayOf(-1f, 1f)) {
                    Matrix.translateM(partMat, 0, headMat, 0, side * 0.118f * faceR, -0.03f, 0.01f)
                    Matrix.scaleM(partMat, 0, 0.085f, 0.17f, 0.11f)
                    shader.drawMesh(meshes.sphere, vpMatrix, partMat, hairDark, specular = 0.2f)
                }
            }
        }
    }

    private fun copyMat(dst: FloatArray, src: FloatArray) {
        System.arraycopy(src, 0, dst, 0, 16)
    }
}
