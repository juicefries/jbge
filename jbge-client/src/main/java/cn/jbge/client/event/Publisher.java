/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2026 juicefries
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 *
 */

package cn.jbge.client.event;

import cn.jbge.api.Identifier;
import cn.jbge.api.Registrable;
import io.github.juicefries.fct.util.Lock;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * <h2>Client Event Publisher</h2>
 *
 * <p>
 *     Publishes client events to its subscribers.
 *     <br>
 *     Publication is lazy: {@link #publish()} only marks the publisher as pending,
 *     and subscribers are notified when {@link #poll(ClientEvent)} is called.
 *     <br>
 *     A publisher may be declared disposable so that it only delivers once.
 * </p>
 *
 * @since 0.0.3
 * @version 1.0
 * @see Subscriber
 * @see ClientEvent
 * @see Identifier
 * @author juicefries
 */
public final class Publisher implements Registrable<Publisher> {

    private static final Logger log = LogManager.getLogger(Publisher.class);

    /**
     * The identifier of this publisher.
     * @since 0.0.3
     * @see Identifier
     */
    public final Identifier identifier;

    /**
     * Whether this publisher only delivers once.
     * @since 0.0.3
     * @see Publisher#isDisposableConsumption()
     * @see Publisher#isConsumed()
     */
    public final boolean disposableConsumption;

    /**
     * Used to store fields of subscribers.
     * @since 0.0.3
     * @see Identifier
     * @see Subscriber
     */
    private final Map<Identifier, Subscriber> subscribers = new ConcurrentHashMap<>();

    /**
     * Release status flag.
     * @since 0.0.3
     * @see Publisher#publish()
     * @see Publisher#poll(ClientEvent)
     * @see Publisher#isPublish()
     */
    private final AtomicBoolean publish = new AtomicBoolean(false);

    /**
     * Status flag in publishing.
     * @since 0.0.3
     * @see Publisher#poll(ClientEvent)
     * @see Publisher#isPublishing()
     */
    private final AtomicBoolean publishing = new AtomicBoolean(false);

    /**
     * Flag indicating the consumed status.
     * @since 0.0.3
     * @see Publisher#poll(ClientEvent)
     * @see Publisher#isConsumed()
     */
    private final AtomicBoolean consumed = new AtomicBoolean(false);

    /**
     * Identifier counter
     *
     * <p>
     *     Used to provide randomly generated identifiers for {} with this method.
     * </p>
     *
     * @since 0.0.3
     * @see Identifier
     * @see Publisher#subscribe(Subscriber)
     */
    private final AtomicLong identifierCounter = new AtomicLong(0L);

    /**
     * Counter update lock.
     * @since 0.0.3
     * @see Identifier
     * @see Publisher#subscribe(Subscriber)
     */
    private final Lock counterUpdateLock = Lock.build(Publisher.class,"CounterUpdateLock");

    /**
     * Creates a publisher.
     *
     * @param identifier the identifier of this publisher.
     * @param disposable whether this publisher only delivers once.
     * @throws NullPointerException if {@code identifier} is null.
     * @since 0.0.3
     */
    public Publisher(Identifier identifier,boolean disposable) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        this.identifier = identifier;
        this.disposableConsumption = disposable;
    }

    /**
     * Creates a publisher that can deliver repeatedly.
     *
     * @param identifier the identifier of this publisher.
     * @throws NullPointerException if {@code identifier} is null.
     * @since 0.0.3
     * @see #Publisher(Identifier, boolean)
     */
    public Publisher(Identifier identifier) {
        this(identifier,false);
    }

    /**
     * Subscribes a subscriber with the given identifier.
     *
     * <p>
     *     The identifier is reserved for this subscription and can be used with
     *     {@link #unsubscribe(Identifier)} to cancel it.
     * </p>
     *
     * @param identifier the identifier associated with the subscriber.
     * @param subscriber the subscriber to notify.
     * @return the subscribed subscriber.
     * @throws NullPointerException if {@code identifier} or {@code subscriber} is null.
     * @throws IllegalArgumentException if the identifier is already occupied.
     * @since 0.0.3
     */
    @Contract("null, _ -> fail; !null, null -> fail")
    public @NonNull Subscriber subscribe(Identifier identifier, Subscriber subscriber) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        if (subscriber == null) {
            throw new NullPointerException("subscriber is null!");
        }
        if (contains(identifier)) {
            throw new IllegalArgumentException("This position is already occupied!");
        }
        subscribers.put(identifier, subscriber);
        return subscriber;
    }

    /**
     * Subscribes a subscriber and generates an identifier for this subscription.
     *
     * <p>
     *     The generated identifier is derived from this publisher's identifier
     *     and can be used with {@link #unsubscribe(Identifier)} to cancel the subscription.
     *     <br>
     *     The specific format is as follows.
     *     <br>
     *     <blockquote><pre>
     *         long value = identifierCounter.getAndAdd(1L);
     *         String path = "publisher_" + this.identifier.path() + "_" + value;
     *         Identifier identifier = Identifier.withNamespace(this.identifier.id(),path);
     *     </pre></blockquote><p>
     * </p>
     *
     * @param subscriber the subscriber to notify.
     * @return the generated identifier of this subscription.
     * @throws NullPointerException if {@code subscriber} is null.
     * @since 0.0.3
     * @see #subscribe(Identifier, Subscriber)
     */
    @Contract("null -> fail")
    public @NonNull Identifier subscribe(Subscriber subscriber) {
        if (subscriber == null) {
            throw new NullPointerException("subscriber is null!");
        }

        long[] value = new long[1];
        synchronized (counterUpdateLock) {
            value[0] = identifierCounter.getAndAdd(1L);
        }
        String path = "publisher_" + this.identifier.path() + "_" + value[0];
        Identifier identifier = Identifier.withNamespace(this.identifier.id(),path);
        subscribe(identifier,subscriber);
        return identifier;
    }

    /**
     * Cancels the subscription with the given identifier.
     *
     * @param identifier the identifier of the subscription to cancel.
     * @return the removed subscriber.
     * @throws NullPointerException if {@code identifier} is null.
     * @throws IllegalArgumentException if no subscription exists for the identifier.
     * @since 0.0.3
     */
    public Subscriber unsubscribe(Identifier identifier) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        if (!contains(identifier)) {
            throw new IllegalArgumentException("The corresponding subscriber does not exist!");
        }
        return subscribers.remove(identifier);
    }

    /**
     * Marks this publisher as pending publication.
     *
     * <p>
     *     This method does not notify subscribers immediately.
     *     <br>
     *     Multiple calls before the next {@link #poll(ClientEvent)} are merged into a single notification.
     * </p>
     *
     * @since 0.0.3
     * @see #poll(ClientEvent)
     */
    public void publish() {
        if (publish.compareAndSet(false,true)) {
            log.log(Level.ALL,"Publisher: {} has been marked as pending publication.",identifier);
        }
    }

    /**
     * <h2>Delivers the pending event to all subscribers.</h2>
     *
     * <p>
     *     If there is no pending publication, or another delivery is already in progress,
     *     this call does nothing.
     *     <br>
     *     A disposable publisher delivers only once; later publications are discarded.
     *     <br>
     *     An exception thrown by a subscriber is logged and does not stop the remaining subscribers.
     * </p>
     *
     * @param event the client event delivered to subscribers.
     * @since 0.0.3
     * @see #publish()
     * @see Subscriber#onNotice(ClientEvent)
     */
    public void poll(ClientEvent event) {
        // 状态检查，不符合旧打日志加提前返回
        if (!publishing.compareAndSet(false,true)) {
            log.trace("Publisher: {} is currently in the process of publishing; this publishing call is invalid.",identifier);
            return;
        }

        // 二段检查
        if (!publish.compareAndSet(true,false)) {
            publishing.set(false);
            return;
        }

        // 一次性消费检查
        if (disposableConsumption && !consumed.compareAndSet(false,true)) {
            publishing.set(false);
            log.trace("Publisher: {} This publisher only consumes once, has been consumed, and has returned early.",this.identifier);
            return;
        }
        log.log(Level.ALL,"Publisher: {} begins notifying subscribers.",identifier);

        // 类型为LinkedHashSet<Map.Entry<Identifier, Subscriber>>
        var entries = new LinkedHashSet<>(subscribers.entrySet());

        // 遍历
        for (var entry : entries) {
            // 一般不太可能是null
            if (entry == null) continue;

            // 取临时变量
            Identifier identifier = entry.getKey();
            Subscriber subscriber = entry.getValue();

            // 标识符为null则跳过
            if (identifier == null) continue;
            // 订阅者为null则移除并打日志
            if (subscriber == null) {
                unsubscribe(entry.getKey());
                log.warn("Subscriber: the value of {} is null and has been cleared.",identifier);
                continue;
            }

            // try包起来进行通知
            try {
                subscriber.onNotice(event);
                log.log(Level.ALL,"Publisher: {} started notifying subscriber : {} completed.",this.identifier,identifier);
            } catch (Throwable e) {
                log.error("Publisher: {} encountered an error while notifying subscribers: {}.",
                        identifier,this.identifier, e
                );
            }
        }
        // 通知完成打日志并设置标志位
        log.log(Level.ALL,"Publisher: {} Notification has been completed.",identifier);
        publishing.set(false);
    }

    /**
     * Returns whether this publisher only delivers once.
     *
     * @return {@code true} when this publisher only delivers once, otherwise {@code false}.
     * @since 0.0.3
     * @see Publisher#disposableConsumption
     */
    public boolean isDisposableConsumption() {
        return disposableConsumption;
    }

    /**
     * Returns whether this publisher has been consumed.
     *
     * <p>
     *     Only a disposable publisher is ever marked as consumed;
     *     a reusable publisher always returns {@code false}.
     * </p>
     *
     * @return {@code true} when the disposable publisher has delivered once, otherwise {@code false}.
     * @since 0.0.3
     * @see Publisher#isDisposableConsumption()
     * @see Publisher#consumed
     */
    public boolean isConsumed() {
        return consumed.get();
    }

    /**
     * Returns whether this publisher has a pending publication.
     *
     * @return {@code true} when publication is pending, otherwise {@code false}.
     * @since 0.0.3
     * @see Publisher#publish
     */
    public boolean isPublish() {
        return publish.get();
    }

    /**
     * Returns whether this publisher is currently notifying subscribers.
     *
     * @return {@code true} while notification is in progress, otherwise {@code false}.
     * @since 0.0.3
     * @see Publisher#publishing
     */
    public boolean isPublishing() {
        return publishing.get();
    }

    /**
     * Returns whether a subscriber exists under the given identifier.
     *
     * @param identifier the subscription identifier to check.
     * @return {@code true} when a subscriber exists, otherwise {@code false}.
     * @throws NullPointerException if {@code identifier} is null.
     * @since 0.0.3
     */
    public boolean contains(Identifier identifier) throws NullPointerException {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }

        return subscribers.containsKey(identifier);
    }

    /**
     * Returns this publisher.
     *
     * @return this publisher.
     * @since 0.0.3
     */
    @Override
    public Publisher quote() {
        return this;
    }

    /**
     * Returns the identifier of this publisher.
     *
     * @return the identifier.
     * @since 0.0.3
     */
    @Override
    public Identifier getIdentifier() {
        return identifier;
    }

    @Override
    public String toString() {
        return "Publisher[" + identifier + "]";
    }

}
