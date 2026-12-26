# Publisher

If you need the Chinese version, see [中文](/docs/zh_CN/api/client/event/Publisher.md)

`cn.jbge.client.event.Publisher` (implements `Registrable<Publisher>`)

Publishes client events to its subscribers. Publication is lazy: `publish()` only sets a mark, and notification actually happens in `poll(ClientEvent)`.

## Fields and constructors

- `public final Identifier identifier`: the publisher identifier.
- `public final boolean disposableConsumption`: whether this is a one-shot publisher.

| Constructor | Description |
| --- | --- |
| `Publisher(Identifier identifier, boolean disposable)` | A `null` `identifier` throws `NullPointerException`. |
| `Publisher(Identifier identifier)` | Reusable, with `disposable = false`. |

## Subscriptions

| Method | Description |
| --- | --- |
| `Subscriber subscribe(Identifier identifier, Subscriber subscriber)` | Subscribes under the given identifier and returns `subscriber`. A `null` argument throws `NullPointerException`; an identifier already in use throws `IllegalArgumentException`. |
| `Identifier subscribe(Subscriber subscriber)` | Generates a subscription identifier, subscribes, and returns that identifier. A `null` `subscriber` throws `NullPointerException`. Generation rule: the namespace is the publisher identifier's `id()` and the path is `publisher_<publisher path>_<n>`, where `n` starts at 0 and increases by one each time. |
| `Subscriber unsubscribe(Identifier identifier)` | Cancels the subscription and returns the removed subscriber. A `null` `identifier` throws `NullPointerException`; an absent one throws `IllegalArgumentException`. |
| `boolean contains(Identifier identifier)` | Whether a subscription exists for the identifier. A `null` `identifier` throws `NullPointerException`. |

## Publishing and polling

`publish()`: marks the publisher as pending publication without notifying immediately. Multiple `publish()` calls before the next `poll` are merged into one notification.

`poll(ClientEvent event)`: delivers the pending event.

- Returns immediately if a notification is already in progress, or if there is no pending mark.
- A one-shot publisher is marked as consumed (`consumed`) the first time it delivers; later `poll` calls do not notify.
- Takes a snapshot of the subscribers and calls `onNotice(event)` on each one.
- An exception thrown by one subscriber is logged and does not stop notification of the rest.
- Clears the in-progress state when notification ends.

## State

| Method | Description |
| --- | --- |
| `isDisposableConsumption()` | Whether this is a one-shot publisher. |
| `isConsumed()` | Whether a one-shot publisher has been consumed; always `false` for reusable publishers. |
| `isPublish()` | Whether there is a pending publication mark. |
| `isPublishing()` | Whether notification is in progress. |

`getIdentifier()` returns the identifier, `quote()` returns `this`, and `toString()` returns `Publisher[identifier]`.

## Automatic polling

The client startup entry calls `Client.Functions.PUBLISHERS_POLL` after each event round; it iterates over `ClientRegistries.PUBLISHER` and calls `poll` on each entry. For a custom publisher to join this polling, register it in `ClientRegistries.PUBLISHER`; [Publishers](Publishers.md)'s `createAndRegister` creates and registers it in one step. Unregistered publishers can still be polled manually.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
