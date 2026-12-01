package com.drivedeck.tubedeck.data.model
import org.junit.Assert.*
import org.junit.Test
class GlobalVideoQualityTest {
    @Test fun choicesRoundTrip() { GlobalVideoQuality.options.forEach { assertEquals(it,GlobalVideoQuality.label(GlobalVideoQuality.height(it))) } }
    @Test fun fixedSelectionIndependentOfNetwork() { for(choice in GlobalVideoQuality.options.filter { it != "Auto" }) { val h=GlobalVideoQuality.height(choice); assertEquals(choice, GlobalVideoQuality.download(h,true)); assertEquals(choice,GlobalVideoQuality.download(h,false)); assertEquals(choice,GlobalVideoQuality.download(h,null)) } }
    @Test fun autoAdapts() { assertEquals("1080p",GlobalVideoQuality.download(0,true)); assertEquals("360p",GlobalVideoQuality.download(0,false)); assertEquals("1080p",GlobalVideoQuality.download(0,null)) }
}
