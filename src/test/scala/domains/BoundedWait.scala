package domains

import java.util.concurrent.atomic.AtomicInteger

import org.apache.pekko.actor.typed.{Behavior, BehaviorInterceptor, TypedActorContext}
import org.apache.pekko.actor.typed.scaladsl.Behaviors

import scala.reflect.ClassTag

/** The wait of the example actor tests, bounded instead of fixed (2026-12-27).
  *
  * These tests send a message into an actor system and then look at what came out the
  * other end. They used to sleep a fixed 200 or 300 ms before looking, which is a race:
  * measured, the report reaches the sink 82 to 88 ms after the send on an idle machine
  * and up to 170 ms on a saturated one, and Dev's gate of 2026-12-27 missed 300 ms once,
  * in the first suite of a freshly forked test process. A test now waits until the thing
  * it is about to assert has happened, or until a deadline passes; when the deadline
  * passes the test's own assertions fail as they did before.
  *
  * Test support only: no definition, nothing generated, nothing outside src/test.
  */
object BoundedWait {

  /** Waits until `done` holds or `seconds` have passed; answers whether it holds. */
  def until(done: => Boolean, seconds: Int = 10): Boolean = {
    val deadline = System.nanoTime() + seconds * 1000000000L
    while (!done && System.nanoTime() < deadline) Thread.sleep(5)
    done
  }

  /** `behavior`, counting in `received` each message it has finished processing.
    *
    * For an actor whose effect cannot be seen from outside until it stops: the aerial
    * `Consumer` accumulates in a buffer of its own and writes the sink only on its stop
    * signal, so there is nothing to poll at the sink before the system terminates, and
    * terminating before the message is processed drops it. The count is taken AFTER the
    * behavior has handled the message; signals pass through untouched.
    */
  def counting[M: ClassTag](behavior: Behavior[M], received: AtomicInteger): Behavior[M] =
    Behaviors.intercept(() => new BehaviorInterceptor[M, M] {
      override def aroundReceive(context: TypedActorContext[M], message: M, target: BehaviorInterceptor.ReceiveTarget[M]): Behavior[M] = {
        val next = target(context, message)
        received.incrementAndGet()
        next
      }
    })(behavior)
}
