package com.apptasticsoftware.rssreader.util;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Represents a statistical report for a feed of items.
 * Contains aggregated information such as total item count,
 * publication date range, daily distribution, and most active author.
 */
public class FeedStatisticsReport {

    private final long totalItemCount;
    private final ZonedDateTime earliestPubDate;
    private final ZonedDateTime latestPubDate;
    private final Map<LocalDate, Long> dailyPublicationCount;
    private final String mostActiveAuthor;
    private final long mostActiveAuthorItemCount;

    FeedStatisticsReport(long totalItemCount, ZonedDateTime earliestPubDate, ZonedDateTime latestPubDate,
                         Map<LocalDate, Long> dailyPublicationCount, String mostActiveAuthor,
                         long mostActiveAuthorItemCount) {
        this.totalItemCount = totalItemCount;
        this.earliestPubDate = earliestPubDate;
        this.latestPubDate = latestPubDate;
        this.dailyPublicationCount = dailyPublicationCount != null
                ? Collections.unmodifiableMap(dailyPublicationCount)
                : Collections.emptyMap();
        this.mostActiveAuthor = mostActiveAuthor;
        this.mostActiveAuthorItemCount = mostActiveAuthorItemCount;
    }

    /**
     * Get the total number of items in the feed.
     *
     * @return total item count
     */
    public long getTotalItemCount() {
        return totalItemCount;
    }

    /**
     * Get the earliest publication date among all items.
     *
     * @return earliest publication date, or empty if no items with valid dates
     */
    public Optional<ZonedDateTime> getEarliestPubDate() {
        return Optional.ofNullable(earliestPubDate);
    }

    /**
     * Get the latest publication date among all items.
     *
     * @return latest publication date, or empty if no items with valid dates
     */
    public Optional<ZonedDateTime> getLatestPubDate() {
        return Optional.ofNullable(latestPubDate);
    }

    /**
     * Get the distribution of items by publication date.
     *
     * @return an unmodifiable map mapping dates to item counts
     */
    public Map<LocalDate, Long> getDailyPublicationCount() {
        return dailyPublicationCount;
    }

    /**
     * Get the author with the most items.
     *
     * @return most active author name, or empty if no items with valid authors
     */
    public Optional<String> getMostActiveAuthor() {
        return Optional.ofNullable(mostActiveAuthor);
    }

    /**
     * Get the number of items published by the most active author.
     *
     * @return number of items from the most active author
     */
    public long getMostActiveAuthorItemCount() {
        return mostActiveAuthorItemCount;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        FeedStatisticsReport that = (FeedStatisticsReport) o;
        return totalItemCount == that.totalItemCount
                && mostActiveAuthorItemCount == that.mostActiveAuthorItemCount
                && Objects.equals(earliestPubDate, that.earliestPubDate)
                && Objects.equals(latestPubDate, that.latestPubDate)
                && Objects.equals(dailyPublicationCount, that.dailyPublicationCount)
                && Objects.equals(mostActiveAuthor, that.mostActiveAuthor);
    }

    @Override
    public int hashCode() {
        return Objects.hash(totalItemCount, earliestPubDate, latestPubDate,
                dailyPublicationCount, mostActiveAuthor, mostActiveAuthorItemCount);
    }

    @Override
    public String toString() {
        return "FeedStatisticsReport{" +
                "totalItemCount=" + totalItemCount +
                ", earliestPubDate=" + earliestPubDate +
                ", latestPubDate=" + latestPubDate +
                ", dailyPublicationCount=" + dailyPublicationCount +
                ", mostActiveAuthor='" + mostActiveAuthor + '\'' +
                ", mostActiveAuthorItemCount=" + mostActiveAuthorItemCount +
                '}';
    }
}
