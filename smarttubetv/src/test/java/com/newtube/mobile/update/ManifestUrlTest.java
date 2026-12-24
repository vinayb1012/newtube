package com.newtube.mobile.update;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertSame;

import org.junit.Test;

/** Which update manifest a build follows (AppUpdates.manifestUrlsForPackage). */
public class ManifestUrlTest {
    private static final String[] PLAIN = {"https://example.test/newtube.json"};

    @Test
    public void plainBuildUsesThePlainManifest() {
        assertSame(PLAIN, AppUpdates.manifestUrlsForPackage("io.github.aleixrodriala.arc", PLAIN));
    }

    @Test
    public void modBuildUsesTheModManifest() {
        String[] urls = AppUpdates.manifestUrlsForPackage("io.github.aleixrodriala.arc.mod", PLAIN);
        assertArrayEquals(new String[] {
                "https://github.com/vinayb1012/newtube/releases/latest/download/newtube-mod.json"}, urls);
    }

    @Test
    public void lookalikePackagesStayPlain() {
        assertSame(PLAIN, AppUpdates.manifestUrlsForPackage("com.example.modern", PLAIN));
        assertSame(PLAIN, AppUpdates.manifestUrlsForPackage(null, PLAIN));
    }
}
