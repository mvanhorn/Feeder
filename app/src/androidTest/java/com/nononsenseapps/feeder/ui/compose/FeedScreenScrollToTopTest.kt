package com.nononsenseapps.feeder.ui.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.nononsenseapps.feeder.R
import com.nononsenseapps.feeder.ui.compose.feed.FeedScreenType
import com.nononsenseapps.feeder.ui.compose.feed.FeedScrollToTopAction
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

@RunWith(Parameterized::class)
class FeedScreenScrollToTopTest(
    private val screenType: FeedScreenType,
) {
    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0}")
        fun layouts() = FeedScreenType.values().toList()
    }

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun actionReturnsFeedToStart() {
        val count = mutableIntStateOf(0)
        composeTestRule.setContent {
            val list = rememberLazyListState()
            val grid = rememberLazyStaggeredGridState()
            Column {
                FeedScrollToTopAction(screenType, list, grid, haveVisibleFeedItems = count.intValue > 0)
                if (count.intValue == 0) return@Column
                when (screenType) {
                    FeedScreenType.FeedList ->
                        LazyColumn(Modifier.height(200.dp), state = list) {
                            items(count.intValue) { Text("Headline $it", Modifier.height(50.dp)) }
                        }
                    FeedScreenType.FeedGrid ->
                        LazyVerticalStaggeredGrid(StaggeredGridCells.Fixed(2), Modifier.height(200.dp), state = grid) {
                            items(count.intValue) { Text("Headline $it", Modifier.height(50.dp)) }
                        }
                }
            }
        }

        val description = InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.scroll_to_top)
        val action = composeTestRule.onNodeWithContentDescription(description)
        action.assertDoesNotExist()
        composeTestRule.runOnIdle { count.intValue = 1 }
        composeTestRule.onNodeWithText("Headline 0").assertIsDisplayed()
        action.assertDoesNotExist()

        composeTestRule.runOnIdle { count.intValue = 50 }
        val feed = composeTestRule.onNode(hasScrollAction())
        feed.performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, 10f) }
        action.performClick()
        action.assertDoesNotExist()

        feed.performScrollToIndex(30)
        action.performClick()
        composeTestRule.onNodeWithText("Headline 0").assertIsDisplayed()
        action.assertDoesNotExist()

        feed.performScrollToIndex(30)
        action.assertIsDisplayed()
        composeTestRule.runOnIdle { count.intValue = 0 }
        feed.assertDoesNotExist()
        action.assertDoesNotExist()
    }
}
