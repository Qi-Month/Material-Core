# Material Core

声明一种材料, 自动生成对应的物品, 方块, 流体, 模型, 掉落表, 标签和语言条目.

## 组成

材料本身只描述属性, 不耦合注册逻辑. 注册, 资源生成和客户端着色由以下四个部分推导:

- `MaterialDefinition`: 名称, 颜色, 挖掘等级, 硬度与抗性, 贴图命名空间, 创造模式标签页, 以及启用的产物类型.
- `IMaterialKind`: 产物对应的注册表及标签目录. 内置实现见 `MaterialKinds`.
- `IMaterialType`: 单个产物的生成规则, 包含 ID 格式, 贴图层, 额外贴图和标签模板. 内置实现见 `MaterialTypes`.
- `IMiningLevel`: 原版与 Forge `NEEDS_*_TOOL` 方块标签的封装. 内置实现见 `MiningLevels`.

## 注册时机

材料必须在 `RegisterMaterialEvent` 中声明. 该事件实现 `IModBusEvent`, 在 `NewRegistryEvent` 阶段通过 `ModLoader.postEventWrapContainerInModOrder` 触发. 不要使用 `MinecraftForge.EVENT_BUS`, 该总线此时尚未启动, 事件会被直接丢弃.

事件执行完毕后, 按固定顺序执行收尾:

1. 补充默认创造模式标签页
2. 按同 ID 去重
3. 逐个类型注册
4. 生成运行时资源

注册项不会直接写入注册表, 而是进入待办队列, 在各注册表的 `RegisterEvent` 阶段分批 flush. 因此材料的命名空间可以指定为任意模组, 不限于本模组.

## 资源与着色

模型, blockstate, 掉落表, 标签和 `en_us` 语言条目均在运行时生成, 打包为内置资源包并在 `AddPackFindersEvent` 注入, 无需运行 datagen 或手写 JSON.

贴图不包含在内置资源包中, 而是从材料指定的命名空间按固定路径读取:

- 物品层: `item/material/color/<layer>`
- 方块: `block/material/color/<类型声明的 texture>`
- 流体: 使用类型自带的 still 与 flowing 贴图, 材料可单独覆盖

贴图本身为灰度, 客户端根据 tint index 动态着色; 第二层是否使用副色由类型的 `tintsSecondary` 决定.

## 作为依赖引入

坐标为 `top.matcha:material-core`, 仓库地址 `https://maven.lirxowo.com/releases`.

```groovy
repositories {
	maven {
		url = "https://maven.lirxowo.com/releases"
	}
}

dependencies {
	modImplementation fg.deobf("top.matcha:material-core:1.0.0-1.20.1-forge")
}
```

发布的 jar 是重混淆产物, 方法名与开发环境不一致, 直接用 `modImplementation` 引入会在编译期报找不到方法, 必须经 `fg.deobf` 转换. 版本号取仓库 `maven-metadata.xml` 的 `release` 字段, 格式为 `<模组版本>-<minecraft 版本>-<loader>`, 例如 `1.0.0-1.20.1-forge`. 同一模组的不同游戏版本共用同一条路径, 靠版本号区分.

本库把 KubeJS, Mekanism, JEI 等声明为运行时依赖, 只在开发环境启动时解析, 不参与编译期传递. 引用 `compat.kubejs` 下的脚本侧 API 时需要自行声明 KubeJS. 若启动时因缺少上游仓库解析失败, 关闭依赖传递:

```groovy
modImplementation(fg.deobf("top.matcha:material-core:1.0.0-1.20.1-forge")) {
	transitive = false
}
```

## KubeJS

在 `startup_scripts` 中编写:

```js
MaterialEvents.register((event) => {
	event.setNamespace("material_core")
	event.setCreativeTab("minecraft:ingredients")

	event.register("chromium")
		.color(0xEBE3E4, 0xB2ACAD)
		.isMetal()
		.ingot()
		.dust()
})
```

事件对象负责管理命名空间, 默认标签页与材料列表; `register` 返回 `MaterialDefinition`, 后续的链式配置方法均定义在该类上. 事件层级设置的命名空间与标签页作为默认值, 单个材料可随时覆盖.

## 联动与扩展

- **Mekanism**: 矿浆 (Slurry) 类型依赖 Mekanism. 未安装时跳过该类型并记录日志, 材料的其余类型正常注册. KubeJS 与 Mekanism 均为可选依赖.
- **新增产物类型**: 向 `MaterialTypes` 添加 `IMaterialType` 实例.
- **新增注册目标**: 向 `MaterialKinds` 添加 `IMaterialKind` 实例, 并在 `MaterialRegistrar` 中补充对应的分派逻辑.
- **自定义注册行为**: 继承或实现 `IMaterialType` 并覆写 `register` 方法.

主类命名为 `MaterialDefinition` 而非 `Material`, 是为了避免 KubeJS 生成类型声明时将短名 `Material` 冲突解析为 Minecraft 原版的渲染材质类.