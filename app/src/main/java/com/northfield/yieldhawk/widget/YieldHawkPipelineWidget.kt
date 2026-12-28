package com.northfield.yieldhawk.widget

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.yieldhawk.MainActivity
import com.northfield.yieldhawk.R
import com.northfield.yieldhawk.data.export.DealExporter
import com.northfield.yieldhawk.data.local.YieldHawkDatabase
import com.northfield.yieldhawk.data.local.toDomain
import com.northfield.yieldhawk.domain.engine.SampleDeals
import com.northfield.yieldhawk.domain.engine.UnderwritingEngine
import com.northfield.yieldhawk.domain.model.DealWithDetails
import com.northfield.yieldhawk.domain.model.DscrHealth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class YieldHawkPipelineWidget : GlanceAppWidget() {

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        val topDeals = loadTopDeals(context)
        provideContent {
            GlanceTheme {
                WidgetContent(context = context, topDeals = topDeals)
            }
        }
    }

    private suspend fun loadTopDeals(context: Context): List<DealWithDetails> {
        val dao = YieldHawkDatabase.getInstance(context).dealDao()
        val stored = dao.getAllDealsOnce().map { it.toDomain() }
        val deals = stored.ifEmpty { SampleDeals.defaultDeals() }
        val withMetrics =
            deals.map { deal ->
                DealWithDetails(
                    deal = deal,
                    rehabItems = emptyList(),
                    metrics = UnderwritingEngine.computeMetrics(deal),
                )
            }
        return UnderwritingEngine.rankTopDealsForWidget(withMetrics, limit = 3)
    }
}

@Composable
private fun WidgetContent(
    context: Context,
    topDeals: List<DealWithDetails>,
) {
    val bgColor = ColorProvider(android.graphics.Color.parseColor("#0F171E"))
    val cardColor = ColorProvider(android.graphics.Color.parseColor("#182430"))
    val titleColor = ColorProvider(android.graphics.Color.parseColor("#F1F5F9"))
    val subtitleColor = ColorProvider(android.graphics.Color.parseColor("#A6B8C9"))
    val safeColor = ColorProvider(android.graphics.Color.parseColor("#2DD4BF"))
    val watchColor = ColorProvider(android.graphics.Color.parseColor("#F59E0B"))
    val dangerColor = ColorProvider(android.graphics.Color.parseColor("#FCA5A5"))

    val launchIntent =
        Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

    Column(
        modifier =
            GlanceModifier
                .fillMaxSize()
                .background(bgColor)
                .padding(12.dp)
                .clickable(actionStartActivity(launchIntent)),
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = context.getString(R.string.widget_header_title),
                style =
                    TextStyle(
                        color = titleColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    ),
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = context.getString(R.string.widget_header_badge),
                style =
                    TextStyle(
                        color = safeColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                    ),
            )
        }
        Spacer(modifier = GlanceModifier.height(8.dp))

        if (topDeals.isEmpty()) {
            Text(
                text = context.getString(R.string.widget_empty_state),
                style = TextStyle(color = subtitleColor, fontSize = 12.sp),
            )
        } else {
            topDeals.forEachIndexed { index, item ->
                WidgetDealRow(
                    context = context,
                    item = item,
                    cardColor = cardColor,
                    titleColor = titleColor,
                    subtitleColor = subtitleColor,
                    safeColor = safeColor,
                    watchColor = watchColor,
                    dangerColor = dangerColor,
                )
                if (index < topDeals.lastIndex) {
                    Spacer(modifier = GlanceModifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
private fun WidgetDealRow(
    context: Context,
    item: DealWithDetails,
    cardColor: ColorProvider,
    titleColor: ColorProvider,
    subtitleColor: ColorProvider,
    safeColor: ColorProvider,
    watchColor: ColorProvider,
    dangerColor: ColorProvider,
) {
    val dealIntent =
        Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_DEAL_ID, item.deal.id)
        }
    val dscrColor =
        when (item.metrics.dscrHealth) {
            DscrHealth.SAFE -> safeColor
            DscrHealth.WATCH -> watchColor
            DscrHealth.DANGER -> dangerColor
        }
    Row(
        modifier =
            GlanceModifier
                .fillMaxWidth()
                .background(cardColor)
                .cornerRadius(8.dp)
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .clickable(actionStartActivity(dealIntent)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = GlanceModifier.defaultWeight()) {
            Text(
                text = item.deal.title,
                maxLines = 1,
                style =
                    TextStyle(
                        color = titleColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    ),
            )
            Text(
                text =
                    context.getString(
                        R.string.widget_coc_label,
                        DealExporter.formatPct(item.metrics.cashOnCashPct),
                    ),
                maxLines = 1,
                style = TextStyle(color = subtitleColor, fontSize = 10.sp),
            )
        }
        Spacer(modifier = GlanceModifier.width(8.dp))
        Text(
            text = DealExporter.formatRatio(item.metrics.dscr),
            style =
                TextStyle(
                    color = dscrColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                ),
        )
    }
}

class YieldHawkWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = YieldHawkPipelineWidget()
}

object YieldHawkWidgetUpdater {
    fun requestUpdate(context: Context) {
        if (Build.FINGERPRINT.equals("robolectric", ignoreCase = true)) {
            return
        }
        CoroutineScope(Dispatchers.IO).launch {
            runCatching { YieldHawkPipelineWidget().updateAll(context.applicationContext) }
        }
    }
}
