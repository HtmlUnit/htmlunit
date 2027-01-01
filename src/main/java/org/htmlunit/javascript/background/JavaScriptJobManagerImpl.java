/*
 * Copyright (c) 2002-2027 Gargoyle Software Inc.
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

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.ref.WeakReference;
import java.util.PriorityQueue;
import java.util.concurrent.atomic.AtomicInteger;

import org.htmlunit.Page;
import org.htmlunit.WebWindow;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * <p>Default implementation of {@link JavaScriptJobManager}.</p>
 *
 * <p>This job manager class is guaranteed not to keep old windows in memory (no window memory leaks).</p>
 *
 * <p>This job manager is serializable, but any running jobs are transient and are not serialized.</p>
 *
 * <p>The instance itself is the monitor (synchronized methods, wait / notifyAll); the class is
 * package private and only exposed through the {@link JavaScriptJobManager} interface.</p>
 *
 * @author Daniel Gredler
 * @author Katharina Probst
 * @author Amit Manjhi
 * @author Ronald Brill
 * @author Carsten Steul
 */
@SuppressWarnings("PMD.AvoidSynchronizedAtMethodLevel")
class JavaScriptJobManagerImpl implements JavaScriptJobManager {

    /**
     * The window to which this job manager belongs (weakly referenced, so as not
     * to leak memory). Not final because it has to be restored by {@link #readObject(ObjectInputStream)}.
     */
    private transient WeakReference<WebWindow> window_;

    /**
     * True after deserialization; the event loop is not running and has
     * to be started with the first job added.
     */
    private transient volatile boolean startEventLoop_;

    /**
     * Queue of jobs that are scheduled to run. This is a priority queue, sorted
     * by closest target execution time.
     */
    private transient PriorityQueue<JavaScriptJob> scheduledJobsQ_ = new PriorityQueue<>();

    private transient JavaScriptJob currentlyRunningJob_;

    /** The time {@link #currentlyRunningJob_} was scheduled for; a periodic job is already rescheduled. */
    private transient long currentlyRunningJobExecutionTime_;

    /** A counter used to generate the IDs assigned to {@link JavaScriptJob}s. */
    private static final AtomicInteger NEXT_JOB_ID_ = new AtomicInteger(1);

    /** Logging support. */
    private static final Logger LOG = LoggerFactory.getLogger(JavaScriptJobManagerImpl.class);

    /**
     * Creates a new instance.
     *
     * @param window the window associated with the new job manager
     */
    JavaScriptJobManagerImpl(final WebWindow window) {
        window_ = new WeakReference<>(window);
    }

    /** {@inheritDoc} */
    @Override
    public synchronized int getJobCount() {
        return getJobCount(null);
    }

    /** {@inheritDoc} */
    @Override
    public synchronized int getJobCount(final JavaScriptJobFilter filter) {
        int count = 0;
        // a running periodic job is also part of the queue (for the next run); don't count it twice
        if (currentlyRunningJob_ != null && !scheduledJobsQ_.contains(currentlyRunningJob_)
                && (filter == null || filter.passes(currentlyRunningJob_))) {
            count++;
        }
        for (final JavaScriptJob job : scheduledJobsQ_) {
            if (filter == null || filter.passes(job)) {
                count++;
            }
        }
        return count;
    }

    /** {@inheritDoc} */
    @Override
    public int addJob(final JavaScriptJob job, final Page page) {
        final WebWindow w = getWindow();
        if (w == null) {
            /*
             * The window to which this job manager belongs has been garbage
             * collected. Don't spawn any more jobs for it.
             */
            return 0;
        }
        if (w.getEnclosedPage() != page) {
            /*
             * The page requesting the addition of the job is no longer contained by
             * our owner window. Don't let it spawn any more jobs.
             */
            return 0;
        }
        final int id = NEXT_JOB_ID_.getAndIncrement();
        job.setId(Integer.valueOf(id));

        if (startEventLoop_) {
            // registering the window more than once does no harm
            startEventLoop_ = false;
            w.getWebClient().getJavaScriptEngine().registerWindowAndMaybeStartEventLoop(w);
        }

        synchronized (this) {
            scheduledJobsQ_.add(job);

            if (LOG.isDebugEnabled()) {
                LOG.debug("job added to queue");
                LOG.debug("    window is: " + w);
                LOG.debug("    added job: " + job);
                LOG.debug("after adding job to the queue, the queue is: ");
                printQueue();
            }

            notifyAll();
        }

        return id;
    }

    /** {@inheritDoc} */
    @Override
    public synchronized void removeJob(final int id) {
        // the current job is maybe still waiting for the end of the script calling this
        if (currentlyRunningJob_ instanceof JavaScriptExecutionJob executionJob
                && executionJob.getId().intValue() == id) {
            executionJob.cancel();
        }

        for (final JavaScriptJob job : scheduledJobsQ_) {
            final int jobId = job.getId().intValue();
            if (jobId == id) {
                scheduledJobsQ_.remove(job);
                notifyAll();
                break;
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    public synchronized void stopJob(final int id) {
        // at the moment the same as removeJob(int) because we
        // do not touch the current job
        removeJob(id);
    }

    /** {@inheritDoc} */
    @Override
    public synchronized void removeAllJobs() {
        scheduledJobsQ_.clear();
        notifyAll();
    }

    /** {@inheritDoc} */
    @Override
    @SuppressWarnings("PMD.GuardLogStatement")
    public int waitForJobs(final long timeoutMillis) {
        final boolean debug = LOG.isDebugEnabled();
        if (debug) {
            LOG.debug("Waiting for all jobs to finish (will wait max " + timeoutMillis + " millis).");
        }
        if (timeoutMillis > 0) {
            long now = System.currentTimeMillis();
            final long end = now + timeoutMillis;

            synchronized (this) {
                while (getJobCount() > 0 && now < end) {
                    try {
                        wait(end - now);
                    }
                    catch (final InterruptedException e) {
                        if (LOG.isWarnEnabled()) {
                            LOG.warn("InterruptedException while in waitForJobs, stop waiting");
                        }

                        // restore interrupted status and stop waiting; every further
                        // wait() would throw again immediately
                        Thread.currentThread().interrupt();
                        break;
                    }
                    // maybe a change triggers the wakeup; we have to recalculate the
                    // wait time
                    now = System.currentTimeMillis();
                }
            }
        }
        final int jobs = getJobCount();
        if (debug) {
            LOG.debug("Finished waiting for all jobs to finish (final job count is " + jobs + ").");
        }
        return jobs;
    }

    /** {@inheritDoc} */
    @Override
    public int waitForJobsStartingBefore(final long delayMillis) {
        return waitForJobsStartingBefore(delayMillis, -1, null);
    }

    /** {@inheritDoc} */
    @Override
    public int waitForJobsStartingBefore(final long delayMillis, final long timeoutMillis) {
        return waitForJobsStartingBefore(delayMillis, timeoutMillis, null);
    }

    /** {@inheritDoc} */
    @Override
    public int waitForJobsStartingBefore(final long delayMillis, final JavaScriptJobFilter filter) {
        return waitForJobsStartingBefore(delayMillis, -1, filter);
    }

    /** {@inheritDoc} */
    @Override
    @SuppressWarnings("PMD.GuardLogStatement")
    public int waitForJobsStartingBefore(final long delayMillis, final long timeoutMillis,
            final JavaScriptJobFilter filter) {
        final boolean debug = LOG.isDebugEnabled();

        long now = System.currentTimeMillis();
        long end = now + timeoutMillis;
        if (timeoutMillis < 0 || timeoutMillis < delayMillis) {
            end = -1;
        }

        final long latestExecutionTime = System.currentTimeMillis() + delayMillis;
        if (debug) {
            LOG.debug("Waiting for all jobs that have execution time before "
                  + delayMillis + " (" + latestExecutionTime + ") to finish");
        }

        final long interval = Math.max(40, delayMillis);
        synchronized (this) {
            boolean pending = hasPendingJob(latestExecutionTime, filter);
            while (pending && (end == -1 || now < end)) {
                try {
                    final long waitTime = (end == -1)
                                ? Math.max(40, interval)
                                : Math.max(40, Math.min(interval, end - now));
                    wait(waitTime);
                }
                catch (final InterruptedException e) {
                    if (LOG.isWarnEnabled()) {
                        LOG.warn("InterruptedException while in waitForJobsStartingBefore, stop waiting");
                    }

                    // restore interrupted status and stop waiting; every further
                    // wait() would throw again immediately
                    Thread.currentThread().interrupt();
                    break;
                }

                pending = hasPendingJob(latestExecutionTime, filter);
                if (pending) {
                    now = System.currentTimeMillis();
                }
            }
        }

        final int jobs = getJobCount(filter);
        if (debug) {
            LOG.debug("Finished waiting for all jobs that have target execution time earlier than "
                + latestExecutionTime + ", final job count is " + jobs);
        }
        return jobs;
    }

    /**
     * Checks for a job, running or waiting in the queue, that is scheduled before the given time.
     *
     * @param latestExecutionTime the time
     * @param filter the filter for the jobs to check; {@code null} for all jobs
     * @return {@code true} if there is such a job
     */
    private boolean hasPendingJob(final long latestExecutionTime, final JavaScriptJobFilter filter) {
        if (currentlyRunningJob_ != null && currentlyRunningJobExecutionTime_ < latestExecutionTime
                && (filter == null || filter.passes(currentlyRunningJob_))) {
            return true;
        }
        // the first job of the queue is not enough, jobs to be executed asap are in front of all others
        for (final JavaScriptJob job : scheduledJobsQ_) {
            if (job.getTargetExecutionTime() < latestExecutionTime && (filter == null || filter.passes(job))) {
                return true;
            }
        }
        return false;
    }

    /** {@inheritDoc} */
    @Override
    public synchronized void shutdown() {
        scheduledJobsQ_.clear();
        notifyAll();
    }

    /**
     * Returns the window to which this job manager belongs, or {@code null} if
     * it has been garbage collected.
     *
     * @return the window to which this job manager belongs, or {@code null} if
     *         it has been garbage collected
     */
    private WebWindow getWindow() {
        return window_.get();
    }

    /**
     * Utility method to print current queue.
     */
    private void printQueue() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("------ printing JavaScript job queue -----");
            LOG.debug("  number of jobs on the queue: " + scheduledJobsQ_.size());
            int count = 1;
            for (final JavaScriptJob job : scheduledJobsQ_) {
                LOG.debug("  " + count + ")  Job target execution time: " + job.getTargetExecutionTime());
                LOG.debug("      job to string: " + job);
                LOG.debug("      job id: " + job.getId());
                if (job.isPeriodic()) {
                    LOG.debug("      period: " + job.getPeriod().intValue());
                }
                count++;
            }
            LOG.debug("------------------------------------------");
        }
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     */
    @Override
    public synchronized String jobStatusDump(final JavaScriptJobFilter filter) {
        final String lineSeparator = System.lineSeparator();

        final StringBuilder status = new StringBuilder(512)
                .append("------ JavaScript job status -----")
                .append(lineSeparator);

        if (null != currentlyRunningJob_ && (filter == null || filter.passes(currentlyRunningJob_))) {
            status.append("  current running job: ").append(currentlyRunningJob_.toString())
                .append("      job id: ").append(currentlyRunningJob_.getId())
                .append(lineSeparator)
                .append(lineSeparator)
                .append(lineSeparator);
        }
        status.append("  number of jobs on the queue: ")
            .append(scheduledJobsQ_.size())
            .append(lineSeparator);

        int count = 1;
        for (final JavaScriptJob job : scheduledJobsQ_) {
            if (filter == null || filter.passes(job)) {
                final long now = System.currentTimeMillis();
                final long execTime = job.getTargetExecutionTime();
                status.append("  ").append(count).append(")  Job target execution time: ")
                        .append(execTime).append(" (should start in ")
                        .append((execTime - now) / 1000d).append("s)")
                        .append(lineSeparator)
                        .append("      job to string: ").append(job)
                        .append(lineSeparator).append("      job id: ").append(job.getId())
                    .append(lineSeparator);
                if (job.isPeriodic()) {
                    status.append("      period: ")
                        .append(job.getPeriod().toString())
                        .append(lineSeparator);
                }
                count++;
            }
        }
        status.append("------------------------------------------")
            .append(lineSeparator);

        return status.toString();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized JavaScriptJob getEarliestJob() {
        return scheduledJobsQ_.peek();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized JavaScriptJob getEarliestJob(final JavaScriptJobFilter filter) {
        if (filter == null) {
            return scheduledJobsQ_.peek();
        }

        // the iterator of a PriorityQueue is not sorted
        JavaScriptJob earliestJob = null;
        for (final JavaScriptJob job : scheduledJobsQ_) {
            if (filter.passes(job) && (earliestJob == null || job.compareTo(earliestJob) < 0)) {
                earliestJob = job;
            }
        }
        return earliestJob;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @SuppressWarnings("PMD.GuardLogStatement")
    public boolean runSingleJob(final JavaScriptJob givenJob) {
        assert givenJob != null;
        final JavaScriptJob job = getEarliestJob();
        if (job != givenJob) {
            return false;
        }

        final long currentTime = System.currentTimeMillis();
        if (job.getTargetExecutionTime() > currentTime) {
            return false;
        }

        final boolean debug = LOG.isDebugEnabled();

        synchronized (this) {
            if (!scheduledJobsQ_.remove(job)) {
                // removed in the meantime (e.g. clearInterval() or the page was replaced)
                return false;
            }
            currentlyRunningJob_ = job;
            currentlyRunningJobExecutionTime_ = job.getTargetExecutionTime();
            // no need to notify if processing is started

            // we have to do this inside the sync block because the removeJob() methods
            // only looks at the scheduledJobsQ_
            if (job.isPeriodic()) {
                final long jobPeriod = job.getPeriod().longValue();

                // reference: http://ejohn.org/blog/how-javascript-timers-work/
                final long missedPeriods = (currentTime - job.getTargetExecutionTime()) / jobPeriod + 1;
                job.setTargetExecutionTime(job.getTargetExecutionTime() + missedPeriods * jobPeriod);

                // queue to run again after the next period
                if (debug) {
                    LOG.debug("Rescheduling periodic job " + job);
                }
                scheduledJobsQ_.add(job);
                notifyAll();
            }
        }

        if (debug) {
            final String periodicJob = job.isPeriodic() ? "interval " : "";
            LOG.debug("Starting " + periodicJob + "job " + job);
        }
        try {
            job.run();
        }
        catch (final RuntimeException e) {
            LOG.error("Job run failed with unexpected RuntimeException: " + e.getMessage(), e);
        }
        finally {
            synchronized (this) {
                if (job == currentlyRunningJob_) {
                    currentlyRunningJob_ = null;
                }
                notifyAll();
            }
        }
        if (debug) {
            final String periodicJob = job.isPeriodic() ? "interval " : "";
            LOG.debug("Finished " + periodicJob + "job " + job);
        }
        return true;
    }

    /**
     * Our own serialization (to handle the weak reference).
     * The window is part of the serialized object graph anyway (it holds this job manager),
     * therefore only a back reference is written here.
     *
     * @param out the stream to write to
     * @throws IOException in case of error
     */
    private void writeObject(final ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        out.writeObject(getWindow());
    }

    /**
     * Our own serialization (to handle the weak reference).
     *
     * @param in the stream to read from
     * @throws IOException in case of error
     * @throws ClassNotFoundException in case of error
     */
    private void readObject(final ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        window_ = new WeakReference<>((WebWindow) in.readObject());
        startEventLoop_ = true;

        // we do not store the jobs (at the moment)
        scheduledJobsQ_ = new PriorityQueue<>();
        currentlyRunningJob_ = null;
    }
}
