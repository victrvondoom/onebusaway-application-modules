[Open GitHub comparison and pull request form](https://github.com/OneBusAway/onebusaway-application-modules/compare/main...victrvondoom:fix/496-dynamic-trip-service-date?expand=1)

# Match dynamic trips to their service date in route and stop filters

Refs #496. Thanks to @MyTricks-code for tracing the affected code paths.

A dynamic trip's stop times are offsets from the service date in its ID. The route and stop filters were comparing those offsets directly to the query window. A 10:00 trip on November 15 could therefore appear on November 16, while a 25:00 trip on November 15 could be missed by an early November 16 query.

This puts both intervals on the same timeline before testing for overlap. It preserves agency-specific query windows and keeps genuinely overlapping overnight trips. Scheduled-trip filtering and dynamic-cache pruning are unchanged, so this PR does not close the entire issue.

**Verification:** Four new regressions failed against the old helper; all five focused cases pass with the fix. Java 11 Maven packaging for the transit-data-federation module and its dependencies passed (250 tests passed, one skipped). The packaged JAR matched all five fixed outcomes in the before-and-after fixture below. No live feed or deployed API was used.

![Five synthetic fixtures show that stale daytime trips are excluded and overlapping overnight trips are included after the fix.](https://raw.githubusercontent.com/victrvondoom/onebusaway-application-modules/2103c08e512ad52cc023794219a51a9a96cf4cd9/demo-media/oba-496-window-comparison.png)
