package dev.chetpati.common.logging;

import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;
import org.slf4j.spi.LoggingEventBuilder;
import org.slf4j.spi.NOPLoggingEventBuilder;

/**
 * Provides a single place to log messages, exceptions, and structured
 * properties without repeating level checks or builder setup across the codebase.
 *
 * @author chetpati
 * @since 1.0
 */
public class Logger {

  /** Trace log level. */
  public static final Level TRACE = Level.TRACE;
  /** Debug log level. */
  public static final Level DEBUG = Level.DEBUG;
  /** Info log level. */
  public static final Level INFO  = Level.INFO;
  /** Warn log level. */
  public static final Level WARN  = Level.WARN;
  /** Error log level. */
  public static final Level ERROR = Level.ERROR;
  /** Trace log level. */

  private static org.slf4j.Logger getLogger() {
    return StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE)
        .walk(frames -> frames
            .filter(f -> !f.getClassName().equals(Logger.class.getName())
                && !f.getClassName().startsWith("java.")
                && !f.getClassName().startsWith("sun."))
            .findFirst()
            .map(f -> LoggerFactory.getLogger(f.getDeclaringClass()))
            .orElse(LoggerFactory.getLogger(Logger.class)));
  }

  private static LoggingEventBuilder builder(Level level, Throwable ex, Map<String, Object> props) {
    if (!LoggerFactory.getLogger(Logger.class).isEnabledForLevel(level)) {
      return NOPLoggingEventBuilder.singleton();
    }
    org.slf4j.Logger log = getLogger();
    final AtomicReference<LoggingEventBuilder> b =
        new AtomicReference<LoggingEventBuilder>(log.atLevel(level));
    if (level == Level.TRACE) {
      StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE)
          .walk(frames -> frames
              .filter(f -> !f.getClassName().equals(Logger.class.getName())
                  && !f.getClassName().startsWith("java.")
                  && !f.getClassName().startsWith("sun."))
              .findFirst())
          .ifPresent(f -> b.set(b.get()
              .addKeyValue("class",  f.getClassName())
              .addKeyValue("method", f.getMethodName())));
    }
    if (ex != null) {
      b.set(b.get().setCause(ex));
    }
    if (props != null) {
      props.forEach((k, v) -> {
        if (k != null) {
          b.set(b.get().addKeyValue(k, v));
        } else {
          getLogger().warn("Null key in log props, value: {}", v);
        }
      });
    }
    return b.get();
  }

  /**
   * Logs a message at the specified level.
   *
   * @param level the log level
   * @param msg the log message
   */
  public static void log(Level level, String msg) {
    builder(level, null, null).log(msg);
  }

  /**
   * Logs an exception at the specified level.
   *
   * @param level the log level
   * @param ex the exception to log, or null if none
   */
  public static void log(Level level, Throwable ex) {
    String msg = "";
    if (ex != null) {
      msg = ex.getMessage();
    }
    builder(level, ex, null).log(msg);
  }

  /**
   * Logs a message with an exception at the specified level.
   *
   * @param level the log level
   * @param msg the log message
   * @param ex the exception to log, or null if none
   */
  public static void log(Level level, String msg, Throwable ex) {
    builder(level, ex, null).log(msg);
  }

  /**
   * Logs a message with structured properties at the specified level.
   *
   * @param level the log level
   * @param msg the log message
   * @param props key-value properties to attach, or null if none
   */
  public static void log(Level level, String msg, Map<String, Object> props) {
    builder(level, null, props).log(msg);
  }

  /**
   * Logs an exception with structured properties at the specified level.
   *
   * @param level the log level
   * @param ex the exception to log, or null if none
   * @param props key-value properties to attach, or null if none
   */
  public static void log(Level level, Throwable ex, Map<String, Object> props) {
    String msg = "";
    if (ex != null) {
      msg = ex.getMessage();
    }
    builder(level, ex, props).log(msg);
  }

  /**
   * Logs a message with an exception and structured properties at the specified level.
   *
   * @param level the log level
   * @param msg the log message
   * @param ex the exception to log, or null if none
   * @param props key-value properties to attach, or null if none
   */
  public static void log(Level level, String msg, Throwable ex, Map<String, Object> props) {
    builder(level, ex, props).log(msg);
  }
}