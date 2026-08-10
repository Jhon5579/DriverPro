package com.driverpro.app.ui.components

import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.driverpro.app.monetization.AdsManager
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.AdSize


@Composable
fun AdBanner(
    modifier: Modifier = Modifier
) {

    AndroidView(
        modifier = modifier,

        factory = { context ->

            AdView(context).apply {

                setAdSize(AdSize.BANNER)

                adUnitId = AdsManager.BANNER_TEST_UNIT_ID

                loadAd(
                    AdRequest.Builder()
                        .build()
                )

                layoutParams =
                    ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
            }
        }
    )
}