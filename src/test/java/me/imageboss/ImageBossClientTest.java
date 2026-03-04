package me.imageboss;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ImageBossClientTest {

    @Test
    void createsBasicCdnUrl() {
        ImageBossClient client = ImageBossClient.newBuilder("mywebsite-images").build();

        String url = client.createUrl("examples/02.jpg", Operation.cdn());

        assertEquals("https://img.imageboss.me/mywebsite-images/cdn/examples/02.jpg", url);
    }

    @Test
    void createsWidthUrlWithOption() {
        ImageBossClient client = ImageBossClient.newBuilder("mywebsite-images").build();

        String url = client.createUrl("examples/02.jpg", Operation.width(700), Option.blur(4));

        assertEquals("https://img.imageboss.me/mywebsite-images/width/700/blur:4/examples/02.jpg", url);
    }

    @Test
    void signsUrlWithBossToken() {
        ImageBossClient client = ImageBossClient.newBuilder("mysecureimages")
                .secret("my-secret")
                .build();

        String url = client.createUrl("width/500/01.jpg", Operation.cdn());

        assertTrue(url.startsWith("https://img.imageboss.me/mysecureimages/cdn/width/500/01.jpg?bossToken="));
        String token = url.substring(url.indexOf("bossToken=") + "bossToken=".length());
        assertEquals(64, token.length());
    }

    @Test
    void createsExpiringSignedUrl() {
        ImageBossClient client = ImageBossClient.newBuilder("mysecureimages")
                .secret("my-secret")
                .build();

        long expires = 1735689600L;
        String url = client.createSignedUrl("width/500/01.jpg", Operation.cdn(), expires, null);

        assertTrue(url.contains("expires=" + expires));
        assertTrue(url.contains("bossToken="));
    }

    @Test
    void buildsDprSrcset() {
        ImageBossClient client = ImageBossClient.newBuilder("mywebsite-images").build();

        String srcset = client.createDprSrcset("examples/02.jpg", Operation.cover(300, 300), true);

        String[] parts = srcset.split(",");
        assertEquals(5, parts.length);
        assertTrue(srcset.contains("1x"));
        assertTrue(srcset.contains("5x"));
    }

    @Test
    void buildsWidthSrcset() {
        ImageBossClient client = ImageBossClient.newBuilder("mywebsite-images").build();

        String srcset = client.createWidthSrcset("examples/02.jpg", Operation.cdn(), 300, 1000, 0.1);

        assertTrue(srcset.contains("300w"));
        assertTrue(srcset.contains("1000w"));
    }
}

