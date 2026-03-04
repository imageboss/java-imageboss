package me.imageboss;

/**
 * Simple playground to experiment with ImageBossClient.
 *
 * Run from your IDE or with:
 *
 *   javac -cp build/classes/java/main src/test/java/me/imageboss/Playground.java
 *   java -cp build/classes/java/main:build/classes/java/test me.imageboss.Playground
 *
 * (adjust classpath for your environment/OS).
 */
public class Playground {

    public static void main(String[] args) {
        ImageBossClient client = ImageBossClient.newBuilder("mywebsite-images").build();

        String basic = client.createUrl(
            "examples/02.jpg",
            Operation.cover(300, 300),
            Option.formatAuto()
        );

        System.out.println("Basic cover URL:");
        System.out.println(basic);
        System.out.println();

        String cdn = client.createUrl(
            "examples/02.jpg",
            Operation.cdn(),
            Option.blur(4)
        );

        System.out.println("CDN URL with blur:");
        System.out.println(cdn);
        System.out.println();

        String dprSrcset = client.createDprSrcset(
            "examples/02.jpg",
            Operation.cover(300, 300),
            true
        );

        System.out.println("DPR srcset:");
        System.out.println(dprSrcset);
        System.out.println();

        String widthSrcset = client.createWidthSrcset(
            "examples/02.jpg",
            Operation.cdn(),
            300,
            1600,
            0.08
        );

        System.out.println("Width srcset:");
        System.out.println(widthSrcset);
        System.out.println();

        ImageBossClient customDomain = ImageBossClient.newBuilder("mywebsite-images")
            .baseUrl("https://images.example.com")
            .build();

        String customUrl = customDomain.createUrl(
            "examples/02.jpg",
            Operation.cdn(),
            Option.formatAuto()
        );

        System.out.println("Custom domain URL:");
        System.out.println(customUrl);
        System.out.println();

        ImageBossClient signedClient = ImageBossClient.newBuilder("mysecureimages")
            .secret("my-secret")
            .build();

        String signed = signedClient.createUrl(
            "width/500/01.jpg",
            Operation.cdn()
        );

        System.out.println("Signed URL (bossToken):");
        System.out.println(signed);
        System.out.println();

        long expires = (System.currentTimeMillis() / 1000L) + 3600L;
        String expiring = signedClient.createSignedUrl(
            "width/500/01.jpg",
            Operation.cdn(),
            expires,
            null
        );

        System.out.println("Expiring signed URL (bossToken + expires):");
        System.out.println(expiring);
    }
}

