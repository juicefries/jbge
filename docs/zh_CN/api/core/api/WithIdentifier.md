# WithIdentifier

若需要英文版请见 [English](/docs/en_US/api/core/api/WithIdentifier.md)

`cn.jbge.api.WithIdentifier`（函数式接口）

带标识符的对象接口，只有一个方法：

```java
Identifier getIdentifier();
```

实现时返回的标识符应是固定字段，建议加上 `final` 修饰，并在对象生命周期内保持不变。该接口一般不需要单独使用，主要作为 `Registrable` 的父接口存在。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
