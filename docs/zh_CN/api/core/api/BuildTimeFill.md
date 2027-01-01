# BuildTimeFill

若需要英文版请见 [English](/docs/en_US/api/core/api/BuildTimeFill.md)

`cn.jbge.api.BuildTimeFill`

构建期填充注解，用于标记需要在构建时写入实际值的字段。运行时保留（`@Retention(RUNTIME)`），目标为字段（`@Target(FIELD)`）。

```java
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface BuildTimeFill {

    String value();
}
```

## 用途

`value` 指定要填入的字段引用，推荐直接使用 [Fields](Fields.md) 中的常量。构建脚本负责识别带此注解的字段，并把字段初始化值替换为真实内容。

例如：

```java
@BuildTimeFill(Fields.MOD_ID)
public final static String MOD_ID = "";
```

构建后该字段即为当前模块的模组 ID（例如 `jbge-server`）。

## 支持的字段类型

目前只有两种：

- 字符串字段（`String`）：对应 `Fields.VERSION`、`Fields.JAVA`、`Fields.MOD_ID`；
- 字符串数组字段（`String[]`）：对应 `Fields.COMPATIBLES`。

如果字段类型与要填的内容不匹配，构建不会给它赋值，也不会因此报错。例如 `Fields.COMPATIBLES` 只能放在 `String[]` 字段上，不能放在普通 `String` 字段上。

`Fields.COMPATIBLES` 会直接替换整个数组初始化器，而不是追加已有值；因此带该注解的字段不要手写其他数组元素。字符串字段的初始化器会被替换成实际字符串字面量。

## 与 JSON 占位符的区别

同样的 `Fields` 常量也用于 `mod.json` 和 `mod_loader.json` 中的占位符。JSON 中没有 Java 类型，`${compatibles}` 按数组元素替换规则处理（删除占位元素、填入兼容版本、保留并去重已有元素）；Java 源码中则必须用 `String[]` 字段接收。

构建脚本只会为包含 `@BuildTimeFill` 的文件生成填充后的临时副本，并将其用于编译；不会修改源码树，也不会复制整个项目。构建前应查看 [Fields](Fields.md)、[Version](Version.md) 以及[模组依赖](../../mod/ModuleDependency.md)。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2027-01-01
