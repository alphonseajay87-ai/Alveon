package com.alveon.tv

/** Hosts of well known ad, pop-up and tracking networks. Requests to them are dropped silently. */
object AdBlock {
    private val hosts = hashSetOf(
        "doubleclick.net", "googlesyndication.com", "googleadservices.com", "adservice.google.com", "google-analytics.com",
        "googletagmanager.com", "googletagservices.com", "adnxs.com", "adsrvr.org", "rubiconproject.com", "pubmatic.com",
        "openx.net", "casalemedia.com", "criteo.com", "criteo.net", "taboola.com", "outbrain.com", "revcontent.com", "mgid.com",
        "popads.net", "popcash.net", "propellerads.com", "propu.sh", "onclickads.net", "onclkds.com", "clickadu.com",
        "exoclick.com", "exosrv.com", "exdynsrv.com", "juicyads.com", "trafficjunky.net", "trafficfactory.biz", "adsterra.com",
        "adsterratools.com", "highperformanceformat.com", "profitablegatecpm.com", "adcash.com", "hilltopads.net", "hilltopads.com",
        "a-ads.com", "ad-maven.com", "admaven.com", "bidvertiser.com", "revenuehits.com", "zeropark.com", "richpush.co",
        "pushwhy.com", "pushengage.com", "pushnami.com", "notix.io", "evadav.com", "monetag.com", "pushails.com",
        "ero-advertising.com", "tsyndicate.com", "tubecorporate.com", "realsrv.com", "yandexadexchange.net", "amazon-adsystem.com",
        "adform.net", "smartadserver.com", "advertising.com", "2mdn.net", "moatads.com", "scorecardresearch.com", "quantserve.com",
        "hotjar.com", "clarity.ms", "ads-twitter.com", "ads.yahoo.com", "yieldmo.com", "sharethrough.com", "undertone.com",
        "lijit.com", "spotxchange.com", "springserve.com", "teads.tv", "inmobi.com", "smaato.net", "applovin.com", "adcolony.com",
        "chartboost.com", "vungle.com", "ironsrc.com", "mopub.com", "adsco.re", "adskeeper.com", "dolohen.com", "bvtpk.com",
        "lootlabs.gg", "shorte.st", "linkvertise.com", "ouo.io", "adf.ly", "popunder.net", "popmyads.com", "pop-ads.net",
        "clicksor.com", "cpmstar.com", "adhitzads.com", "adspyglass.com", "kueezrtb.com", "oclasrv.com", "oneclickpop.com",
        "jads.co", "yllix.com", "plugrush.com", "tapad.com", "bluekai.com", "demdex.net", "everesttech.net", "krxd.net"
    )

    fun blocked(host: String?): Boolean {
        var h = host ?: return false
        while (true) {
            if (hosts.contains(h)) return true
            val i = h.indexOf('.')
            if (i < 0) return false
            h = h.substring(i + 1)
        }
    }
}
