package com.apptasticsoftware.rssreader.util;

import com.apptasticsoftware.rssreader.Item;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Comparator;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Utility class for performing statistical analysis on streams of feed items.
 * Provides methods to generate reports containing metrics such as total item count,
 * publication date range, daily distribution, and most active author.
 */
public final class FeedStatistics {

    private FeedStatistics() {
    }

    /**
     * Analyzes a stream of items and generates a statistical report.
     *
     * @param items the stream of items to analyze
     * @param <I>   the type of items, extending {@link Item}
     * @return a {@link FeedStatisticsReport} containing the analysis results
     * @throws IllegalArgumentException if items stream is null
     */
    public static <I extends Item> FeedStatisticsReport analyze(Stream<I> items) {
        Objects.requireNonNull(items, "Items stream must not be null");

        var itemList = items.collect(Collectors.toList());

        long totalItemCount = itemList.size();

        var datedItems = itemList.stream()
                .map(Item::getPubDateAsZonedDateTime)
                .filter(java.util.Optional::isPresent)
                .map(java.util.Optional::get)
                .collect(Collectors.toList());

        ZonedDateTime earliestPubDate = datedItems.stream()
                .min(Comparator.naturalOrder())
                .orElse(null);

        ZonedDateTime latestPubDate = datedItems.stream()
                .max(Comparator.naturalOrder())
                .orElse(null);

        Map<LocalDate, Long> dailyPublicationCount = datedItems.stream()
                .collect(Collectors.groupingBy(
                        ZonedDateTime::toLocalDate,
                        TreeMap::new,
                        Collectors.counting()
                ));

        var authorCounts = itemList.stream()
                .map(Item::getAuthor)
                .filter(java.util.Optional::isPresent)
                .map(java.util.Optional::get)
                .filter(author -> author != null && !author.isBlank())
                .collect(Collectors.groupingBy(
                        author -> author,
                        Collectors.counting()
                ));

        String mostActiveAuthor = null;
        long mostActiveAuthorItemCount = 0;

        if (!authorCounts.isEmpty()) {
            var topEntry = authorCounts.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .orElse(null);

            if (topEntry != null) {
                mostActiveAuthor = topEntry.getKey();
                mostActiveAuthorItemCount = topEntry.getValue();
            }
        }

        return new FeedStatisticsReport(
                totalItemCount,
                earliestPubDate,
                latestPubDate,
                dailyPublicationCount,
                mostActiveAuthor,
                mostActiveAuthorItemCount
        );
    }
}
