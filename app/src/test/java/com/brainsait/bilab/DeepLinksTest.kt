package com.brainsait.bilab

import com.brainsait.bilab.data.DeepLink
import com.brainsait.bilab.data.DeepLinks
import org.junit.Assert.assertEquals
import org.junit.Test

class DeepLinksTest {

    @Test fun schemeChallenge() {
        assertEquals(DeepLink.Challenge("bedsense"), DeepLinks.parse("bilab://open/challenge/bedsense"))
    }

    @Test fun programAlias() {
        assertEquals(DeepLink.Challenge("bpr"), DeepLinks.parse("bilab://open/program/bpr"))
    }

    @Test fun webQueryEncoded() {
        assertEquals(
            DeepLink.Challenge("clinical-edge"),
            DeepLinks.parse("https://fadil369.github.io/bilab/app/?to=challenge%2Fclinical-edge&utm_source=telegram")
        )
    }

    @Test fun webPathForm() {
        assertEquals(DeepLink.Badges, DeepLinks.parse("https://fadil369.github.io/bilab/app/badges"))
    }

    @Test fun tabsAndTrack() {
        assertEquals(DeepLink.Coach, DeepLinks.parse("bilab://open/coach"))
        assertEquals(DeepLink.Profile, DeepLinks.parse("bilab://open/profile"))
        assertEquals(DeepLink.Challenges, DeepLinks.parse("bilab://open/challenges"))
        assertEquals(DeepLink.Track("iot"), DeepLinks.parse("bilab://open/challenges?track=IoT"))
        assertEquals(DeepLink.Track("mobile"), DeepLinks.parse("https://fadil369.github.io/bilab/app/?to=track/mobile"))
    }

    @Test fun embeddedTrackQueryInTarget() {
        // Older bot links embed the query inside the `to` target.
        assertEquals(
            DeepLink.Track("iot"),
            DeepLinks.parse("https://fadil369.github.io/bilab/app/?to=challenges%3Ftrack%3Diot")
        )
    }

    @Test fun shareLinkRoundTrip() {
        assertEquals(DeepLink.Challenge("bedsense"), DeepLinks.parse(DeepLinks.shareLink("challenge/bedsense")))
        assertEquals(DeepLink.Track("mobile"), DeepLinks.parse(DeepLinks.shareLink("track/mobile")))
        assertEquals(DeepLink.Badges, DeepLinks.parse(DeepLinks.shareLink("badges")))
        assertEquals(DeepLink.Coach, DeepLinks.parse(DeepLinks.shareLink("coach")))
    }

    @Test fun rejectsUnknownTargetsAndHosts() {
        assertEquals(DeepLink.Invalid, DeepLinks.parse("bilab://open/challenge/does-not-exist"))
        assertEquals(DeepLink.Invalid, DeepLinks.parse("bilab://open/track/ZZZ"))
        assertEquals(DeepLink.Invalid, DeepLinks.parse("https://example.com/bilab/app/?to=badges"))
        assertEquals(DeepLink.Invalid, DeepLinks.parse("bilab://elsewhere/badges"))
        assertEquals(DeepLink.Invalid, DeepLinks.parse(null))
        assertEquals(DeepLink.Invalid, DeepLinks.parse("not a uri"))
    }
}
