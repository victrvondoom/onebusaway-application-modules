/**
 * Copyright (C) 2024 Cambridge Systematics, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.onebusaway.transit_data_federation.impl;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.TimeZone;

import org.junit.Test;
import org.onebusaway.gtfs.model.AgencyAndId;
import org.onebusaway.gtfs.model.calendar.AgencyServiceInterval;
import org.onebusaway.gtfs.model.calendar.LocalizedServiceId;
import org.onebusaway.gtfs.model.calendar.ServiceDate;
import org.onebusaway.gtfs.model.calendar.ServiceInterval;

public class ServiceIntervalHelperTest {

  private final ServiceIntervalHelper helper = new ServiceIntervalHelper();

  @Test
  public void daytimeTripOnlyAppearsOnItsServiceDate() {
    LocalizedServiceId tripId = dynamicServiceId("2026-11-15");
    ServiceInterval daytimeTrip = new ServiceInterval(10 * 3600, 11 * 3600);

    assertTrue(helper.isServiceIntervalActiveInRange(tripId, daytimeTrip, wholeDay(15)));
    assertFalse(helper.isServiceIntervalActiveInRange(tripId, daytimeTrip, wholeDay(16)));
    assertFalse(helper.isServiceIntervalActiveInRange(tripId, daytimeTrip, wholeDay(14)));
  }

  @Test
  public void overnightTripAppearsInTheFollowingDaysEarlyWindow() {
    ServiceInterval overnightTrip = new ServiceInterval(25 * 3600, 26 * 3600);

    assertTrue(helper.isServiceIntervalActiveInRange(dynamicServiceId("2026-11-15"),
        overnightTrip, window(16, 1, 60)));
    assertFalse(helper.isServiceIntervalActiveInRange(dynamicServiceId("2026-11-15"),
        overnightTrip, window(16, 12, 60)));
  }

  @Test
  public void lateWindowCanIncludeTheNextServiceDatesFirstTrip() {
    ServiceInterval earlyTrip = new ServiceInterval(30 * 60, 45 * 60);

    assertTrue(helper.isServiceIntervalActiveInRange(dynamicServiceId("2026-11-16"),
        earlyTrip, window(15, 23, 120)));
    assertFalse(helper.isServiceIntervalActiveInRange(dynamicServiceId("2026-11-16"),
        earlyTrip, window(15, 21, 120)));
  }

  @Test
  public void sameDateStillRespectsTheAgencyWindow() {
    ServiceInterval daytimeTrip = new ServiceInterval(10 * 3600, 11 * 3600);

    assertTrue(helper.isServiceIntervalActiveInRange(dynamicServiceId("2026-11-15"),
        daytimeTrip, window(15, 10, 60)));
    assertFalse(helper.isServiceIntervalActiveInRange(dynamicServiceId("2026-11-15"),
        daytimeTrip, window(15, 12, 60)));
  }

  @Test
  public void malformedDynamicServiceDateDoesNotMatch() {
    ServiceInterval daytimeTrip = new ServiceInterval(10 * 3600, 11 * 3600);

    assertFalse(helper.isServiceIntervalActiveInRange(dynamicServiceId("2026-11-31"),
        daytimeTrip, wholeDay(15)));
  }

  private static LocalizedServiceId dynamicServiceId(String date) {
    return new LocalizedServiceId(new AgencyAndId("agency", "DYN-" + date),
        TimeZone.getDefault());
  }

  private static AgencyServiceInterval wholeDay(int day) {
    return new AgencyServiceInterval(new ServiceDate(2026, 11, day));
  }

  private static AgencyServiceInterval window(int day, int hour, int minutes) {
    long referenceTime = new ServiceDate(2026, 11, day).getAsDate().getTime()
        + hour * 3600000L;
    return new AgencyServiceInterval(referenceTime, Collections.singletonMap("agency", minutes));
  }
}
