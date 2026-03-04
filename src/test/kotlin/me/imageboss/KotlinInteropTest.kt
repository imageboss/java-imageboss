package me.imageboss

import kotlin.test.Test
import kotlin.test.assertTrue

class KotlinInteropTest {

    @Test
    fun canUseClientFromKotlin() {
        val client = ImageBossClient.newBuilder("mywebsite-images")
            .secret("my-secret")
            .build()

        val url = client.createUrl("examples/02.jpg", Operation.cdn(), Option.formatAuto())

        assertTrue(url.contains("mywebsite-images/cdn"))
    }
}

