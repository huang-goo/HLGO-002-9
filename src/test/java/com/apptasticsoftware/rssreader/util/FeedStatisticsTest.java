package com.apptasticsoftware.rssreader.util;

import com.apptasticsoftware.rssreader.FeedReader;
import com.apptasticsoftware.rssreader.Item;
import com.apptasticsoftware.rssreader.RssReader;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@SuppressWarnings("java:S5738")
class FeedStatisticsTest {

    @Test
    void testAnalyzeWithItems() {
        var items = new FeedReader().read(fromFile("atom-feed-author.xml"));
        var report = FeedStatistics.analyze(items);

        assertEquals(20, report.getTotalItemCount());
        assertTrue(report.getEarliestPubDate().isPresent());
        assertTrue(report.getLatestPubDate().isPresent());
        assertTrue(report.getEarliestPubDate().get().isBefore(report.getLatestPubDate().get()));

        assertFalse(report.getDailyPublicationCount().isEmpty());
        assertTrue(report.getDailyPublicationCount().containsKey(LocalDate.of(2025, 12, 19)));
        assertTrue(report.getDailyPublicationCount().containsKey(LocalDate.of(2025, 12, 18)));

        long totalFromDaily = report.getDailyPublicationCount().values().stream()
                .mapToLong(Long::longValue)
                .sum();
        assertEquals(20, totalFromDaily);
    }

    @Test
    void testAnalyzeEmptyStream() {
        var report = FeedStatistics.analyze(Stream.empty());

        assertEquals(0, report.getTotalItemCount());
        assertFalse(report.getEarliestPubDate().isPresent());
        assertFalse(report.getLatestPubDate().isPresent());
        assertTrue(report.getDailyPublicationCount().isEmpty());
        assertFalse(report.getMostActiveAuthor().isPresent());
        assertEquals(0, report.getMostActiveAuthorItemCount());
    }

    @Test
    void testAnalyzeNullStream() {
        assertThrows(NullPointerException.class, () -> FeedStatistics.analyze(null));
    }

    @Test
    void testMostActiveAuthor() {
        var items = new FeedReader().read(fromFile("atom-feed-author.xml"));
        var report = FeedStatistics.analyze(items);

        assertTrue(report.getMostActiveAuthor().isPresent());
        assertTrue(report.getMostActiveAuthorItemCount() > 0);
    }

    @Test
    void testDailyPublicationCountSorted() {
        var items = new FeedReader().read(fromFile("atom-feed-author.xml"));
        var report = FeedStatistics.analyze(items);

        var dates = report.getDailyPublicationCount().keySet().toArray(new LocalDate[0]);
        for (int i = 0; i < dates.length - 1; i++) {
            assertTrue(dates[i].isBefore(dates[i + 1]) || dates[i].isEqual(dates[i + 1]));
        }
    }

    @Test
    void testAnalyzeWithRssFeed() {
        var items = new RssReader().read(fromFile("news.xml"));
        var report = FeedStatistics.analyze(items);

        assertTrue(report.getTotalItemCount() > 0);
    }

    @Test
    void testReportEqualsAndHashCode() {
        var items1 = new FeedReader().read(fromFile("atom-feed-author.xml"));
        var report1 = FeedStatistics.analyze(items1);

        var items2 = new FeedReader().read(fromFile("atom-feed-author.xml"));
        var report2 = FeedStatistics.analyze(items2);

        assertEquals(report1, report2);
        assertEquals(report1.hashCode(), report2.hashCode());
    }

    @Test
    void testReportToString() {
        var items = new FeedReader().read(fromFile("atom-feed-author.xml"));
        var report = FeedStatistics.analyze(items);
        String str = report.toString();

        assertNotNull(str);
        assertTrue(str.contains("totalItemCount"));
        assertTrue(str.contains("earliestPubDate"));
        assertTrue(str.contains("latestPubDate"));
        assertTrue(str.contains("dailyPublicationCount"));
        assertTrue(str.contains("mostActiveAuthor"));
    }

    private InputStream fromFile(String fileName) {
        return getClass().getClassLoader().getResourceAsStream(fileName);
    }

}
