package org.malenikajkat.promo;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({
    AuthIntegrationTest.class,
    OtpIntegrationTest.class
})
public class MainTest {
}