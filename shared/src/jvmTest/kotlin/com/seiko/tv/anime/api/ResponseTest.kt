package com.seiko.tv.anime.api

import com.seiko.tv.anime.extractDetailResponse
import com.seiko.tv.anime.extractHomeResponse
import com.seiko.tv.anime.extractTagResponse
import com.seiko.tv.anime.extractTimeLineResponse
import com.seiko.tv.anime.extractVideoResponse
import com.seiko.tv.anime.util.parser.KsoupHtmlParser
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Parser regression tests against saved HTML fixtures, revived from the old
 * Hson-based test and now exercising the pure-Kotlin Ksoup parser plus the
 * hand-written extractors.
 */
class ResponseTest {

  private val parser = KsoupHtmlParser()

  private fun fixture(name: String): String =
    checkNotNull(javaClass.getResourceAsStream("/api/$name")) { "missing fixture $name" }
      .bufferedReader().use { it.readText() }

  @Test
  fun homeTest() {
    val response = extractHomeResponse(parser.parse(fixture("sakura_home.html")))
    assertTrue(response.titles.any())
    assertTrue(response.titles[0].isNotEmpty())
    assertTrue(response.groups.any())
    assertTrue(response.groups[0].animes.any())
    assertTrue(response.groups[0].animes[0].title.isNotEmpty())
    assertEquals(response.titles.size, response.groups.size)
    assertTrue(response.tabs.any())
    assertTrue(response.tabs[0].title.isNotEmpty())
  }

  @Test
  fun homeType2Test() {
    val response = extractHomeResponse(parser.parse(fixture("sakura_home_type2.html")))
    assertTrue(response.titles.any(), "$response")
    assertTrue(response.titles[0].isNotEmpty(), "$response")
    assertTrue(response.groups.any(), "$response")
    assertTrue(response.groups[0].animes.any(), "$response")
    assertTrue(response.groups[0].animes[0].title.isNotEmpty(), "$response")
    assertEquals(response.titles.size, response.groups.size, "$response")
  }

  @Test
  fun detailTest() {
    val response = extractDetailResponse(parser.parse(fixture("sakura_detail.html")))
    assertTrue(response.title.isNotEmpty())
    assertTrue(response.cover.isNotEmpty())
    assertTrue(response.alias.isNotEmpty())
    assertEquals(5.0f, response.rating)
    assertTrue(response.tags.isNotEmpty())
    assertEquals("2021", response.tags.find { it.tip.startsWith("上映") }?.titles?.joinToString { it })
    assertEquals("日本", response.tags.find { it.tip.startsWith("地区") }?.titles?.joinToString { it })
    assertContentEquals(listOf("搞笑", "奇幻", "百合", "治愈"), response.tags.find { it.tip.startsWith("类型") }?.titles)
    assertContentEquals(listOf("日语", "tv"), response.tags.find { it.tip.startsWith("标签") }?.titles)
    assertContentEquals(listOf("X动漫"), response.tags.find { it.tip.startsWith("索引") }?.titles)
    assertTrue(response.description.isNotEmpty())
    assertTrue(response.episodeList.isNotEmpty())
    assertTrue(response.relatedList.isNotEmpty())
  }

  @Test
  fun videoTest() {
    val response = extractVideoResponse(parser.parse(fixture("sakura_video.html")))
    assertTrue(response.playUrl.isNotEmpty())
    assertTrue(!response.playUrl.contains("$"))
  }

  @Test
  fun timeLineTest() {
    val response = extractTimeLineResponse(parser.parse(fixture("sakura_home.html")))
    assertTrue(response.tags.isNotEmpty(), "$response")
    assertEquals(response.tags.size, response.tagAnimesList.size)
    assertTrue(response.tagAnimesList[0].animes[0].title.isNotEmpty(), "$response")
  }

  @Test
  fun tagTest() {
    val response = extractTagResponse(parser.parse(fixture("sakura_tag.html")))
    assertEquals("机战动漫", response.title)
    assertTrue(response.animes.isNotEmpty())
    val anime = response.animes[0]
    assertEquals("Muv-Luv Alternative", anime.title)
    assertEquals("http://css.njhzmxx.com/acg/2021/05/27/20210527051205790.jpg", anime.cover)
    assertEquals("/show/5272.html", anime.href)
    assertEquals("更新至1集", anime.update)
    assertTrue(anime.tags.titles.isNotEmpty())
    assertEquals(anime.tags.titles.size, anime.tags.hrefs.size)
    assertEquals("科幻", anime.tags.titles[0])
    assertEquals("/75/", anime.tags.hrefs[0])
    assertTrue(anime.description.startsWith("电视动画"))
  }
}
