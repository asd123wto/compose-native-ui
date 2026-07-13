package xyz.labmem.compose.nativeui.demo

import xyz.labmem.compose.nativeui.demo.generated.resources.Res

/**
 * Demo-owned image URIs.
 *
 * Keeping documentation media in Compose Resources makes the same examples deterministic on
 * Desktop, Android and Web, without depending on remote CORS policies or network availability.
 */
internal object DemoImageAssets {
    val akioni: String
        get() = drawableUri("upload_akioni.jpeg")

    val githubAvatar: String
        get() = drawableUri("upload_github_avatar.jpg")

    val methodDraw: String
        get() = drawableUri("image_method_draw.svg")

    val carousel4: String
        get() = drawableUri("carousel_4.jpeg")

    fun picsum(id: Int): String {
        require(id in 1..10) { "Demo picsum id must be in 1..10: $id" }
        return drawableUri("image_picsum_$id.jpg")
    }

    private fun drawableUri(fileName: String): String = Res.getUri("drawable/$fileName")
}
