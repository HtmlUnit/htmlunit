/*
 * Copyright (c) 2002-2026 Gargoyle Software Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.htmlunit.javascript.background;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang3.mutable.MutableInt;
import org.htmlunit.Page;
import org.htmlunit.WebClient;
import org.htmlunit.WebWindow;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Minimal tests for {@link JavaScriptJobManagerImpl}. Tests which use the full HtmlUnit stack
 * go in {@link JavaScriptJobManagerTest}.
 *
 * @author Daniel Gredler
 * @author Amit Manjhi
 * @author Ronald Brill
 */
public class JavaScriptJobManagerMinimalTest {

    private WebClient client_;
    private WebWindow window_;
    private Page page_;
    private JavaScriptJobManager manager_;
    private DefaultJavaScriptExecutor eventLoop_;
    enum WaitingMode {
        WAIT_STARTING_BEFORE, WAIT_TIMELIMIT,
    }

    /**
     * Initializes variables required by the unit tests.
     */
    @BeforeEach
    public void before() {
        client_ = new WebClient();
        window_ = client_.getCurrentWindow();
        page_ = window_.getEnclosedPage();
        manager_ = window_.getJobManager();
        eventLoop_ = new DefaultJavaScriptExecutor(client_);
        eventLoop_.addWindow(window_);
    }

    /**
     * Shuts down the event loop.
     */
    @AfterEach
    public void after() {
        eventLoop_.shutdown();
        if (client_ != null) {
            client_.close();
        }
    }

    /**
     * Didn't pass reliably.
     * @throws Exception if an error occurs
     */
    @Test
    public void addJob_periodicJob() throws Exception {
        final MutableInt count = new MutableInt(0);
        final JavaScriptJob job = new BasicJavaScriptJob(5, Integer.valueOf(100)) {
            @Override
            public void run() {
                count.increment();
            }
        };
        manager_.addJob(job, page_);
        assertEquals(1, manager_.getJobCount());
        final int remainingJobs = manager_.waitForJobs(1090);
        assertTrue(remainingJobs >= 1, "At least one remaining job expected.");
        assertTrue(count.intValue() >= 10, "Less than 10 jobs (" + count.intValue() + ") processed.");
    }

    /**
     * Test for changes of revision 5589.
     * Ensures that interval jobs are scheduled at fix rate, no matter how long each one takes.
     * This test failed as of revision 5588 as consequence of the single threaded JS execution changes.
     * @throws Exception if an error occurs
     */
    @Test
    public void addJob_periodicJob2() throws Exception {
        final MutableInt count = new MutableInt(0);
        final JavaScriptJob job = new BasicJavaScriptJob(5, Integer.valueOf(200)) {
            @Override
            public void run() {
                if (count.intValue() == 0) {
                    try {
                        Thread.sleep(200);
                    }
                    catch (final InterruptedException e) {
                        // ignore
                    }
                }
                count.increment();
            }
        };
        manager_.addJob(job, page_);
        final int remainingJobs = manager_.waitForJobs(300);
        assertTrue(remainingJobs >= 1);
        // first interval starts at 5 and ends at 205
        // with a fix delay (what would be wrong), we would have second interval start at 205+200 = 405
        // and therefore count == 1
        // with a fix rate (correct), second interval starts at 205 and therefore count == 2
        assertEquals(2, count.intValue());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void addJob_singleExecution() throws Exception {
        final MutableInt count = new MutableInt(0);
        final JavaScriptJob job = new BasicJavaScriptJob(5, null) {
            @Override
            public void run() {
                count.increment();
            }
        };
        manager_.addJob(job, page_);
        assertEquals(1, manager_.getJobCount());
        manager_.waitForJobs(1000);
        assertEquals(1, count.intValue());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void addJob_multipleExecution_removeJob() throws Exception {
        final MutableInt id = new MutableInt();
        final MutableInt count = new MutableInt(0);
        final JavaScriptJob job = new BasicJavaScriptJob(50, Integer.valueOf(50)) {
            @Override
            public void run() {
                count.increment();
                if (count.intValue() >= 5) {
                    manager_.removeJob(id.intValue());
                }
            }
        };
        id.setValue(manager_.addJob(job, page_));
        manager_.waitForJobs(1000);
        assertEquals(5, count.intValue());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void addJob_multipleExecution_removeAllJobs() throws Exception {
        final MutableInt count = new MutableInt(0);
        final JavaScriptJob job = new BasicJavaScriptJob(50, Integer.valueOf(50)) {
            @Override
            public void run() {
                count.increment();
                if (count.intValue() >= 5) {
                    manager_.removeAllJobs();
                }
            }
        };
        manager_.addJob(job, page_);
        manager_.waitForJobs(1000);
        assertEquals(5, count.intValue());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void getJobCount() throws Exception {
        final MutableInt count = new MutableInt();
        final JavaScriptJob job = new BasicJavaScriptJob(50, null) {
            @Override
            public void run() {
                count.setValue(manager_.getJobCount());
            }
        };
        assertEquals(0, manager_.getJobCount());
        manager_.addJob(job, page_);
        manager_.waitForJobs(1000);
        assertEquals(1, count.intValue());
        assertEquals(0, manager_.getJobCount());
    }

    private void waitForCurrentLongJob(final WaitingMode waitingMode, final int expectedFinalJobCount) {
        final JavaScriptJob job = new BasicJavaScriptJob(50, null) {
            // Long job
            @Override
            public void run() {
                try {
                    Thread.sleep(500);
                }
                catch (final InterruptedException expected) {
                    // this is normal
                }
            }
        };
        assertEquals(0, manager_.getJobCount());
        manager_.addJob(job, page_);
        final long delayMillis = 100;
        switch (waitingMode) {
            case WAIT_STARTING_BEFORE:
                manager_.waitForJobsStartingBefore(delayMillis);
                break;
            case WAIT_TIMELIMIT:
                manager_.waitForJobs(delayMillis);
                break;
            default:
                throw new IllegalArgumentException("Not handled");
        }
        assertEquals(expectedFinalJobCount, manager_.getJobCount());
    }

    /**
     * Tests the waitForJobs call when there is an executing long job.
     */
    @Test
    public void waitForJobs_currentLongJob() {
        waitForCurrentLongJob(WaitingMode.WAIT_TIMELIMIT, 1);
    }

    /**
     * Tests the waitForJobsStartingBefore call when there is an executing long job.
     */
    @Test
    public void waitForJobsStartingBefore_currentLongJob() {
        waitForCurrentLongJob(WaitingMode.WAIT_STARTING_BEFORE, 0);
    }

    private void waitForSimpleJobs(final WaitingMode waitingMode, final int expectedFinalJobCount) {
        final JavaScriptJob job1 = new BasicJavaScriptJob(50, null) {
            @Override
            public void run() {
            // Empty.
            }
        };
        final JavaScriptJob job2 = new BasicJavaScriptJob(1000, null) {
            @Override
            public void run() {
            // Empty.
            }
        };
        assertEquals(0, manager_.getJobCount());
        manager_.addJob(job1, page_);
        manager_.addJob(job2, page_);
        final long delayMillis = 250;
        switch (waitingMode) {
            case WAIT_STARTING_BEFORE:
                manager_.waitForJobsStartingBefore(delayMillis);
                break;
            case WAIT_TIMELIMIT:
                manager_.waitForJobs(delayMillis);
                break;
            default:
                throw new IllegalArgumentException("Not handled");
        }
        assertEquals(expectedFinalJobCount, manager_.getJobCount());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void waitForJobs_simpleJobs() throws Exception {
        waitForSimpleJobs(WaitingMode.WAIT_TIMELIMIT, 1);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void waitForJobsStartingBefore_simpleJobs() throws Exception {
        waitForSimpleJobs(WaitingMode.WAIT_STARTING_BEFORE, 1);
    }

    private void waitForComplexJobs(final WaitingMode waitingMode, final int expectedFinalJobCount) {
        final long start = System.currentTimeMillis();
        final JavaScriptJob job1 = new BasicJavaScriptJob(50, null) {
            // This job takes 30ms to complete.
            @Override
            public void run() {
                try {
                    Thread.sleep(30);
                }
                catch (final InterruptedException expected) {
                    // this is normal
                }
            }
        };
        final JavaScriptJob job2 = new BasicJavaScriptJob(60, null) {
            @Override
            public void run() {
            // Empty.
            }
        };
        assertEquals(0, manager_.getJobCount());
        manager_.addJob(job1, page_);
        manager_.addJob(job2, page_);
        // sometimes it takes some time to reach this point
        // to make this test stable we have to take care of that
        final long delayMillis = 70 - (System.currentTimeMillis() - start);
        switch (waitingMode) {
            case WAIT_STARTING_BEFORE:
                manager_.waitForJobsStartingBefore(delayMillis);
                break;
            case WAIT_TIMELIMIT:
                manager_.waitForJobs(delayMillis);
                break;
            default:
                throw new RuntimeException("Unknown value for waitingMode enum " + waitingMode);
        }
        assertEquals(expectedFinalJobCount, manager_.getJobCount());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void waitForJobs_complexJobs() throws Exception {
        //job1 is still running, job2 has not started.
        waitForComplexJobs(WaitingMode.WAIT_TIMELIMIT, 2);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void waitForJobsStartingBefore_complexJobs() throws Exception {
        // the call waits until both job1 and job2 finish.
        waitForComplexJobs(WaitingMode.WAIT_STARTING_BEFORE, 0);
    }

    /**
     * Stops all event loops; the jobs are executed only by calling {@code runSingleJob()}.
     */
    private void stopEventLoops() {
        eventLoop_.shutdown();
        client_.getJavaScriptEngine().prepareShutdown();
    }

    /**
     * A running periodic job is already part of the queue again; it has to be counted only once.
     * @throws Exception if an error occurs
     */
    @Test
    public void jobCount_runningPeriodicJob() throws Exception {
        stopEventLoops();

        final MutableInt count = new MutableInt(0);
        final MutableInt countFiltered = new MutableInt(0);
        final JavaScriptJob job = new BasicJavaScriptJob(0, Integer.valueOf(10_000)) {
            @Override
            public void run() {
                count.setValue(manager_.getJobCount());
                countFiltered.setValue(manager_.getJobCount(j -> true));
            }
        };
        manager_.addJob(job, page_);
        assertTrue(manager_.runSingleJob(job));
        assertEquals(1, count.intValue());
        assertEquals(1, countFiltered.intValue());
        assertEquals(1, manager_.getJobCount());
    }

    /**
     * A running job is counted until it is done.
     * @throws Exception if an error occurs
     */
    @Test
    public void jobCount_runningJob() throws Exception {
        stopEventLoops();

        final MutableInt count = new MutableInt(0);
        final JavaScriptJob job = new BasicJavaScriptJob() {
            @Override
            public void run() {
                count.setValue(manager_.getJobCount());
            }
        };
        manager_.addJob(job, page_);
        assertTrue(manager_.runSingleJob(job));
        assertEquals(1, count.intValue());
        assertEquals(0, manager_.getJobCount());
    }

    /**
     * The earliest job has to be returned, independent of the order the jobs are added.
     * @throws Exception if an error occurs
     */
    @Test
    public void earliestJob_filter() throws Exception {
        stopEventLoops();

        final List<JavaScriptJob> jobs = new ArrayList<>();
        for (final int delay : new int[] {1_000, 9_000, 2_000, 8_000, 7_000, 3_000, 4_000}) {
            final JavaScriptJob job = new BasicJavaScriptJob(delay, null) {
                @Override
                public void run() {
                    // nothing to do
                }
            };
            manager_.addJob(job, page_);
            jobs.add(job);
        }

        assertSame(jobs.get(0), manager_.getEarliestJob(j -> true));
        assertSame(jobs.get(2), manager_.getEarliestJob(j -> j != jobs.get(0)));
        // inside the queue the job with 7s is in front of the job with 3s
        assertSame(jobs.get(5), manager_.getEarliestJob(j -> j != jobs.get(0) && j != jobs.get(2)));
        assertNull(manager_.getEarliestJob(j -> false));
    }

    /**
     * Jobs with a huge difference of the execution time.
     * @throws Exception if an error occurs
     */
    @Test
    public void earliestJob_hugeDelay() throws Exception {
        stopEventLoops();

        final JavaScriptJob job1 = new BasicJavaScriptJob(Integer.MAX_VALUE, null) {
            @Override
            public void run() {
                // nothing to do
            }
        };
        job1.setTargetExecutionTime(job1.getTargetExecutionTime() + 10_000);
        final JavaScriptJob job2 = new BasicJavaScriptJob(1, null) {
            @Override
            public void run() {
                // nothing to do
            }
        };
        manager_.addJob(job1, page_);
        manager_.addJob(job2, page_);
        assertSame(job2, manager_.getEarliestJob());
    }

    /**
     * A job removed after it was selected for execution must not run; and a periodic one is not
     * scheduled again.
     * @throws Exception if an error occurs
     */
    @Test
    public void runSingleJob_removedInTheMeantime() throws Exception {
        stopEventLoops();

        final MutableInt count = new MutableInt(0);
        final JavaScriptJob job = new BasicJavaScriptJob(0, Integer.valueOf(10_000)) {
            private boolean removed_;

            @Override
            public long getTargetExecutionTime() {
                // called by runSingleJob() before the job is taken from the queue
                if (!removed_ && getId() != null) {
                    removed_ = true;
                    manager_.removeJob(getId());
                }
                return super.getTargetExecutionTime();
            }

            @Override
            public void run() {
                count.increment();
            }
        };
        manager_.addJob(job, page_);
        assertFalse(manager_.runSingleJob(job));
        assertEquals(0, count.intValue());
        assertEquals(0, manager_.getJobCount());
    }

    /**
     * The wait has to include a due interval still running, also if the next run is after the given time.
     * @throws Exception if an error occurs
     */
    @Test
    public void waitForJobsStartingBefore_runningPeriodicJob() throws Exception {
        final CountDownLatch started = new CountDownLatch(1);
        final MutableInt count = new MutableInt(0);
        final JavaScriptJob job = new BasicJavaScriptJob(0, Integer.valueOf(100_000)) {
            @Override
            public void run() {
                started.countDown();
                try {
                    Thread.sleep(500);
                }
                catch (final InterruptedException e) {
                    return;
                }
                count.increment();
            }
        };
        manager_.addJob(job, page_);
        assertTrue(started.await(10, TimeUnit.SECONDS));
        assertEquals(1, manager_.waitForJobsStartingBefore(50));
        assertEquals(1, count.intValue());
    }
}
