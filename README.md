# 梦魇之核 · Nightmare Core

一个为 **Minecraft 1.20.1 Forge** 整合包定制的诅咒饰品模组。

玩家将「梦魇之核」佩戴在 Curios 的**梦魇槽**中，换取 3 个**赐福槽**，同时承受**七重诅咒**。核心不再修改任何属性；赐福分为两类：七件**压制赐福**各压制一项诅咒，多件由梦魇专属材料制作的**属性/功能赐福**提供额外能力，但**不压制诅咒**。三个槽位必须在这两类之间取舍。

开发者另有一件测试用饰品「终焉之果」：它可以佩戴在护符槽或赐福槽，并按物品配置压制任意诅咒；它不属于常规的三槽取舍，也没有合成配方。

> 设计核心：**梦核本身不加不减任何属性，只施加七重诅咒。** 玩家可以用最多三件赐福压制三项诅咒，或换取属性/功能，其余诅咒继续生效。

> **1.1.0**：梦魇祭坛支持**同一组输入选择多个产物**。输入后祭坛会找出所有匹配配方并按配方 ID 稳定排序：只有一个候选时保持原来的自动锻造；有多个候选时暂停且不消耗燃料或材料，等待玩家用产物槽下方的左右箭头选择，**选中后才开始锻造**。产物槽内显示候选/当前产物预览，下方显示「选择」或 `1/3` 等页码；悬停可查看产物名称、梦魇值消耗与锻造时长。切换产物会重置进度；已选产物在燃料或输出暂时不足时保留，输入耗尽或不再匹配时清除或自动采用新的唯一候选。选择使用 NBT `SelectedRecipe` 保存，并兼容读取旧版 `ActiveRecipe`。
>
> **1.0.4**：JEI「梦魇祭坛锻造」的输入材料数量改为**槽位内直接显示**。所需数量大于 1 时，在对应输入槽右下角按原版物品堆叠数量样式绘制白色数字角标；例如 `3`、`64`。不再用悬停文字提示数量，并移除了 `jei.nightmare_core.ingredient_count` 的双语文本。数量为 1 时沿用原版习惯不额外显示数字。
>
> **1.0.3**：新增开发者调试饰品**终焉之果**（`nightmare_core:final_fruit`）。可佩戴在标准护符槽（`charm`）或赐福槽（`blessing`）；默认压制全部七重诅咒，手持时 **Shift + 右键** 打开配置界面逐项切换，也可「全部压制 / 全部解除」。选择按物品 NBT（`SuppressedCurses`）保存，多件同时佩戴时压制范围取并集。无合成配方，仅在创造模式物品栏或命令获取。玩家 Curios 槽位绑定补充标准 `charm` 槽；物品使用提供的 16×16 图标与「始于混沌，终于虚空」双语说明。
>
> **1.0.2**：梦魇祭坛锻造配方支持**单格材料数量**。每个材料条目可带 `count`（整数，1–64；缺省为 1），要求对应输入格堆叠达到该数量；祭坛匹配与完成扣除均按实际匹配槽位计算，超出所需数量的物品留在槽内。KubeJS 配方支持 `'3x minecraft:iron_ingot'` 或 `Item.of('minecraft:iron_ingot', 3)` 写法，并新增自定义输入数组组件以保留数量；旧的无数量写法与 22 个内置配方保持默认 1。输入项数量大于 1 时，当时的 JEI 材料槽通过悬停提示显示所需数量（1.0.4 起改为槽位角标）。
>
> **1.0.1**：梦魇祭坛锻造支持按配方配置**锻造时长 `forge_time`**（单位：游戏刻，20 刻 = 1 秒）。默认 **100 刻（5 秒）**，允许范围 **1–72000 刻**；祭坛进度条与完成时间跟随当前配方，切换配方、缺少材料、燃料不足或输出受阻时重置进度。内置 22 个配方显式写入 `forge_time: 100`，保持原有 5 秒时长；旧版 KubeJS 三参数 `event.recipes.nightmare_core.forging(...)` 调用继续使用默认值，第四个参数可设置自定义时长。JEI 产物槽悬停提示显示时长；配方字段、`BlockEntity` 进度与当前配方 ID 均写入 NBT。同步更新的本地可视化编辑器附属可编辑该字段。
>
> **1.0.0**：美术与本地化大版本。整体替换新提供的 **32 张物品图标、2 张槽位图标**与 `models/item/ember_blade.json`（父模型由 `generated` 改为 `minecraft:item/handheld`）。七件压制赐福更名并同步重写风味描述：**守夜甲壳→安眠、余烬心室→佑命、裂梦之牙→砺锋、坚岩坠饰→定知、疾影羽饰→醒识、猎梦之眼→明视、回响铃→晓理**；**祝福袋→赐福瓶**（含使用提示、开出消息与配置标签）。内部注册 ID、配方、数值与贴图文件名均保持不变。
>
> **0.8.38**：五种梦魇专属材料物品显示名更新（仅本地化文本，物品 ID / 配方 / 贴图不变）：**灰烬余烬 → 颅骨片**（`ashen_cinder`）、**潮汐之泪 → 无名血**（`tidal_tear`）、**裂隙碎片 → 瞳齿**（`rift_shard`）、**守夜之眼 → 灰影**（`vigil_eye`）、**空壳残片 → 断指**（`hollow_shell`）。英文名同步为 Skull Shard / Nameless Blood / Eye Tooth / Gray Shadow / Severed Finger。
>
> **0.8.37**：破坏梦魇祭坛时，储存的梦魇值**优先转化为梦魇质**掉落：每 **10 点梦魇值 → 1 个梦魇质**（每 64 个一组），不足 10 点的余数仍以**梦魇碎片**掉落；燃料槽内尚未转化的物品照常作为物品掉落，不丢失也不重复。
>
> **0.8.36**：修正梦魇之眸碰撞箱与眼高：碰撞箱由 0.8×0.8×0.8 改为 **1.0×1.0×1.0**，模型 Y 偏移由 −0.3 调整为 **−0.25** 使其垂直居中（模型高约 1.06 格）；覆写被僵尸硬编码的 `getStandingEyeHeight`（原 1.74 格）→ 眼高回到虹膜中心的 **0.5 格**。同时将**梦魇之心、梦魇之颅的碰撞箱高度从 1.95 格缩减为 1.0 格**（宽度保持 0.6 格），眼高分别改为 0.5 / 0.65 格；EntityType 注册尺寸与 `getDimensions` 同步，构造与每 tick 自动刷新。其余梦魇变体仍保持僵尸尺寸 0.6×1.95。
>
> **0.8.35**：梦魇工坊更名为 **梦魇祭坛**（English: **Nightmare Altar**）：方块/容器界面名称、JEI 分类标题与相关提示文本已更新（注册名 `nightmare_forge` 保持不变以兼容存档与配方）。祭坛方块模型改为从提供的 `梦魇祭坛.bbmodel` 转换的模型（37 个元素 / 222 个面，64×64 透明贴图）：烘焙 Y 轴组旋转与元素旋转，并将坐标/UV 从 Blockbench 空间转换到 Java 方块模型空间。因 1.20.1 原版仅支持单轴且角度只能为 0/±22.5/±45，4 个 `hooked_fang` 近似为不旋转、4 个 `claw_tip` 改用 22.5° 单轴旋转（其余元素保留原旋转）；方块注册 `RenderType.cutout()` 以正确渲染透明贴图。
>
> **0.8.34**：梦魇祭坛 GUI 翻新并加入**梦魇值**燃料储备：主界面替换为新提供的 256×256 贴图（3×3 材料格、燃料槽、新燃料罐与进度箭头），JEI 配方背景也换成新提供的 110×78 版。放入燃料槽的**梦魇碎片自动转化为 1 点梦魇值/个**（保留梦魇质 10 点/个），储量上限 **640**；左侧燃料罐随储量填充，右上角显示「梦魇值 当前/640」，悬停燃料罐有数值提示。每次锻造按配方 `fragment_cost` 从储备扣除；容量满时多余燃料留在槽内，腾出空间后自动继续转化。推动输入（漏斗）与手动放入都会即时转化，储存值写入 NBT。
>
> **0.8.33**：修复 JEI 背景被拉伸的真正原因（0.8.32 只调整了文字位置）。`IGuiHelper.createDrawable(TEXTURE, 0, 0, WIDTH, HEIGHT)` 默认按 **256×256** 的纹理尺寸采样；实际背景图只有 110×78，于是只取了图片左上角的 `110/256 × 78/256` 区域并放大铺满整个背景，导致格子错位、槽位与图标不对应，文字看起来压在格线上。现在改用 `helper.drawableBuilder(TEXTURE, 0, 0, WIDTH, HEIGHT).setTextureSize(WIDTH, HEIGHT).build()`，以图片真实尺寸作为 UV 基准，背景按 1:1 像素显示；保留 110×78 背景与燃料提示居中/自动换行。
>
> **0.8.32**：修复 JEI「梦魇祭坛锻造」配方页的文字重叠/溢出：原先的燃料提示 `需要 N 个梦魇碎片` 直接画在燃料槽上（与物品计数 `16/32...` 重叠，且超出 110 像素背景右边缘）。现在将 JEI 背景高度由 54 扩至 78，燃料提示改为在燃料槽下方**居中并自动换行**绘制（中文单行、英文两行），不再遮挡槽位、计数或溢出背景；燃料槽悬停提示保留。
>
> **0.8.31**：补齐三件缺失物品纹理：**暮色护符（`dusk_charm`）、梦沙袋（`dream_sand_pouch`）、荆棘护腕（`thorn_bracer`）**。新增 16×16 像素图标（`textures/item/*.png`）与 `minecraft:item/generated` 物品模型（`models/item/*.json`），并在 `tools/generate_assets.py` 中加入可复现的图标生成函数。
>
> **0.8.30**：梦魇之手（`hollow_nightmare`）由原版僵尸占位模型替换为 GeckoLib「用手指走路的露骨断手」模型：20 根骨骼 / 67 个立方体、128×128 贴图，接入 `idle`（3.2 秒）/ `walk`（1.04 秒）/ `attack`（1.6 秒）/ `hurt`（0.56 秒）四套动画。音效直接改用原版蜘蛛：待机 `SPIDER_AMBIENT`、受击 `SPIDER_HURT`、死亡 `SPIDER_DEATH`、脚步 `SPIDER_STEP`。至此五种梦魇全部使用 GeckoLib 模型，未使用的僵尸占位渲染器已移除。
>
> **0.8.29**：梦魇之影渲染模型在 0.8.28 的 0.55 倍基础上**放大 1.5 倍**，缩放改为 **0.825**（约 1.95 格 → 约 2.92 格高、约 1.20 格宽）；碰撞箱、属性、动画与无声设定均保持不变。
>
> **0.8.28**：梦魇之影（`vigil_nightmare`）由原版僵尸占位模型替换为 GeckoLib 模型：21 根骨骼 / 106 个立方体、64×64 贴图，接入 `idle`（3.6 秒）/ `walk`（1.6 秒）/ `attack`（1.45 秒）/ `hurt`（0.74 秒）四套动画；模型按 0.55 倍缩放以匹配僵尸尺寸碰撞箱。梦魇之影改为**完全无声**：待机/受击/死亡音效为空，`getSoundVolume()` 返回 0，并屏蔽 `playSound` 与脚步声。
>
> **0.8.27**：梦魇之心（`tidal_nightmare`）由原版僵尸占位模型替换为 GeckoLib「Crimson Flesh Organism / 绯红血肉静态生物」模型：40 个立方体 / 6 根骨骼，512×512 主贴图 + 512×512 自发光贴图（`_e`，通过 `RenderType.eyes` 叠加发光脓泡），接入 4 秒 `idle` 循环动画。梦魇之心音效替换：待机/受击/死亡均使用新的「待机」音效（受击与死亡复用同一文件），不再使用原版僵尸音效。
>
> **0.8.26**：梦魇之颅改为重击型近战：简单/普通/困难攻击伤害 2.1 → **4.2**，两次近战攻击的最短间隔 20 tick → **40 tick**（每 2 秒一击，DPS 与原来持平）；所有梦魇变体新增 `attackIntervalTicks` 配置（梦魇之颅 40，其余 20）。替换梦魇之颅音效：待机/环境音使用「待机」，攻击使用「攻击」，受击与死亡复用攻击音效，不再使用原版僵尸音效。
>
> **0.8.25**：梦魇之颅（`ashen_nightmare`）由原版僵尸占位模型替换为 GeckoLib「寄生体 Parasitic Pod v2」模型：128×128 贴图、51 根骨骼 / 294 个立方体，并接入 `idle` / `walk` / `attack` 三套动画（站立呼吸、八足行走、攻击飞扑）。其它梦魇变体模型不变，梦魇之眸保持 0.8.24-fix 的 Y 轴 -0.3 格偏移。
>
> **0.8.24-fix**：修复移除梦魇之核后赐福槽不消失的问题：在 Curios 界面卸下梦核或使用余烬之刃剥离时，3 个赐福槽会立即收起并把赐福退回背包；重新装备梦核后重新展开 3 个槽位。槽位数据仍保留 3 个基础槽，收起通过运行时临时修饰实现，因此死亡/重进不会丢失赐福。同时将梦魇之眸的 GeckoLib 模型整体下移 0.3 格，使其贴合 0.8×0.8 的碰撞箱。
>
> **0.8.24**：修复开启 `keepInventory`（死亡不掉落）后重生时赐福被卸下的问题。根因是 `PlayerList.respawn` 先移除旧玩家并使 Curios 能力失效，`PlayerEvent.Clone` 期间已无法读取旧饰品栏，死亡快照为空；Curios 重建新玩家饰品栏时又会把暂时无法装备的赐福放进无效队列。现在改为在 `LivingDeathEvent`（能力仍有效、死亡掉落尚未处理）记录梦核与赐福快照，并且只对 keepInventory 死亡在重生后恢复；恢复会逐个 tick 重试，直到赐福回到赐福槽。关闭 keepInventory 时不恢复，赐福仍按 Curios 掉落规则掉落。
>
> **0.8.23**：赐福槽改为**固定 3 个 Curios 槽位**（不再动态增加/移除），移除赐福 `canEquip` 的梦核前置检查；Curios 在反序列化时不会再判定赐福无效，死亡/重进不会卸下。未装备梦核时由 tick 检查把赐福退回背包。
>
> **0.8.22**：登录/重生恢复前先调用 Curios `handleInvalidStacks()`，把被缓存的无效赐福放回背包后再重新装备。
>
> **0.8.21**：修复旧版槽位修饰残留导致的 6 个赐福槽；装备/登录/重生时会清空赐福槽上的旧修饰，只保留一个 +3 永久修饰。
>
> **0.8.20**：梦核的赐福槽改为**永久 Curios 槽位修饰**，在装备时写入持久数据，不再依赖物品动态属性；死亡/重进后槽位不会收缩。
>
> **0.8.19**：再次修复 keepInventory 死亡后赐福被卸下；赐福槽恢复改为持久槽位修饰，不会在后续 tick 中被 Curios 清掉。
>
> **0.8.18**：修复退出世界重进后赐福被自动卸下的问题；登录时会恢复 3 个赐福槽并按退出时快照重新装备。
>
> **0.8.17**：一级赐福可在工作台分解为 4 个梦魇碎片；新增梦魇质（9 碎片合成），在梦魇祭坛中作为价值 10 碎片的燃料。
>
> **0.8.16**：修复死亡开启 `keepInventory` 后重生时赐福被自动卸下的问题；现在会按死亡前快照重新装备梦核与赐福。
>
> **0.8.15**：修复开启 `keepInventory` 时赐福仍会从 Curios 槽掉落的问题。
>
> **0.8.14**：七种压制赐福改为三级饰品；赐福改为逐级晋升；梦魇碎片与材料消耗大幅提高；新增一级/二级赐福与 KubeJS 配方接口。



![items](design/contact_sheet.png)

## 环境

| 项目 | 版本 |
| --- | --- |
| Minecraft | 1.20.1 |
| Forge | 47.4.9（建议 47.4.x） |
| Curios | 5.14.1+1.20.1（必需） |
| GeckoLib | 4.8.3+1.20.1（必需，五种梦魇的模型与动画） |
| JEI | 15.20.0+1.20.1（可选，祭坛配方查看） |
| KubeJS | 2001.6.5+（可选，配方联动；需 Architectury/Rhino） |
| Java | 17 |

## 安装

1. 将 `nightmare_core-1.20.1-1.1.0.jar` 放入整合包的 `mods/`。
2. 确保 `curios-forge-5.14.1+1.20.1.jar` 或更高兼容版本也在 `mods/`。
3. 确保 `geckolib-forge-1.20.1-4.8.3.jar` 或更高兼容版本也在 `mods/`。
4. 可选：安装 JEI 15.20.0+ 以查看梦魇祭坛配方。
5. 可选：安装 KubeJS 2001.6.5+（及 Architectury/Rhino）以使用配方联动接口。
6. 启动游戏。首次启动会生成 `config/nightmare_core-common.toml`。

Curios 和 GeckoLib 都是硬前置，未安装时游戏会在加载阶段提示缺少依赖。模组没有把这两个依赖打包进自身 jar。

## 核心循环

1. 玩家**第一次使用床**时，在床边掉落一枚「梦魇之核」。梦核不再有合成配方。
2. 在 Curios 界面中把核心放入梦魇槽。
3. 核心展开 3 个赐福槽，并施加七重诅咒；未装备核心时赐福槽收起、赐福退回背包。
4. 击杀生物或破坏方块，按幸运等级与「明视」加成判定梦魇碎片。
5. 用碎片制作赐福饰品与特殊道具。
6. 生存模式无法主动取下核心；需要先合成并使用有耐久的「余烬之刃」切断联系。

## 梦魇之核

- 装备槽：梦魇槽（`nightmare`，1 格）。
- 佩戴时展开 3 个 `blessing` 赐福槽；未佩戴核心时收起槽位并把赐福退回背包。
- **不修改任何属性**：没有最大生命值、攻击伤害、护甲、韧性、移速或攻速修正。
- 只施加七重诅咒；诅咒会实时判断当前佩戴的赐福。
- 工具提示：
  - 默认显示七条诅咒名称；
  - 已被对应赐福压制时，名称后显示 **（已被压制）**；
  - 按住 **Shift** 显示每条诅咒的简述。
- 生存模式**无法主动取下**梦魇之核；Curios 的取出/替换会被拒绝。唯一例外是使用有耐久的「余烬之刃」。
- 创造模式可作为管理员逃逸方式直接取下。
- 默认死亡时保留（`keepCoreOnDeath = true`）。这是进度钥匙，避免整合包中因意外死亡导致循环中断。
- 佩戴和取下时会有动作栏提示与灵魂粒子；佩戴期间偶尔出现梦魇粒子。

### 首次获取

- 梦魇之核**没有合成配方**，也不再通过配方书解锁。
- 默认配置下，玩家第一次使用床时会在床边掉落 1 枚梦核。
- 每个玩家只触发一次，通过持久化标记记录；如果玩家已经持有梦核，则只记录标记，不会重复掉落。
- 可在配置中关闭：`nightmare_core.giveCoreOnFirstSleep = false`。关闭后不会自动给予，也没有替代配方。
- 首次睡觉本身不会立即触发梦魇，因为此时梦核还在地上、尚未佩戴。

## 七重诅咒

七重诅咒在核心佩戴期间同时生效，取下核心后全部停止。**每件赐福可以压制一项诅咒**，但只有三个赐福槽，因此最多同时压制三项。

> 开发者调试饰品「终焉之果」不受“三件赐福”的限制，可按配置压制 0–7 项诅咒；它不参与常规玩法平衡。

> 以下数值为默认值。第 2、3、4、6、7、8 项诅咒可在 `config/nightmare_core-common.toml` 的 `curses.*` 中调整；第 1、5 项没有额外配置。

| # | 诅咒 | 效果 | 压制赐福 |
| ---: | --- | --- | --- |
| 1 | 睡眠梦魇 | 上床时按概率生成 1–6 只随机梦魇 | 安眠 |
| 2 | 生命回复上限 | 当前生命最多恢复到上限的 10% + 10% × min(8, 等级/20)，最高 90% | 佑命 |
| 3 | 伤害衰减 | 对他人伤害 ≤5 点时无效；>5 点时减少 20% | 砺锋 |
| 4 | 出生点限制 | 只有 16 格内存在敌对生物时才能保存出生点 | 定知 |
| 5 | 清醒时双倍受伤 | 不处于睡眠状态时，受到的所有伤害 ×2 | 醒识 |
| 6 | 黑暗侵蚀 | 亮度 <3 持续 5 秒后，每秒受到最大生命值 20%（向上取整）的伤害，不致死 | 明视 |
| 7 | 精神失常 | 连续 7 天不入睡后获得「精神失常」 | 晓理 |

### 生命回复上限

- 上限比例：`10% + 10% × min(8, floor(经验等级 / 20))`，最高 **90%**。
- 等级 0：10%；等级 20：20%；……等级 160 及以上：90%。
- 按**当前最大生命值**计算。核心不再改变最大生命值，因此 0 级上限为基础 20 的 10%，即 2 点生命。
- 生命值超过上限时会立即压回；治疗事件也会被截断，不能靠药水绕过。
- 佩戴佑命后该诅咒失效；佑命不再提供最大生命值加成。

### 伤害衰减

- 只影响玩家**对他人**造成的伤害；自伤、黑暗侵蚀和诅咒伤害不受影响。
- 原始伤害 ≤5：完全无效。
- 原始伤害 >5：最终伤害为原始的 **80%**。
- 佩戴砺锋后该诅咒失效。

### 出生点限制

- 通过床、重生锚保存出生点时，检查目标位置周围 16 格内是否有 `Enemy`；没有则取消并提示。
- 管理员 `/spawnpoint` 等 forced 设置会绕过限制。
- 佩戴定知后该诅咒失效。

### 清醒时双倍受伤

- 玩家醒着时受到的所有伤害 ×2；躺在床上的状态不受影响。
- 佩戴醒识后该诅咒失效。

### 黑暗侵蚀

- 使用世界环境亮度（天空光 + 方块光）判断，亮度 **<3** 开始计时。
- 连续 5 秒后，每秒受到 `ceil(最大生命值 × 20%)` 的伤害。
- 伤害**不会致死**：至少保留 1 点生命值。
- 离开黑暗、佩戴明视或取下核心会重置计时。

### 精神失常

- 从进入床铺开始计时；连续 **7 个游戏日（168000 tick）** 未入睡后获得永久「精神失常」效果。
- 移动：客户端每秒有 25% 概率将移动输入反向 1 秒。
- 攻击：20% 概率对自身造成该次攻击 50% 的伤害。
- 入睡或佩戴晓理会清除效果并重置计时。

## 梦魇碎片

只有**核心确实位于梦魇槽**时才可能触发。判定对象是“每次击杀 / 每个被破坏的方块”，成功一次掉落 1–3 个（可配置）。

```
最终概率 = 5% + 5% × floor(幸运属性等级) + 5%（佩戴明视时）
```

- 基础概率 5%，每级幸运 +5%，上限 100%。
- 「明视」额外提供 5% 加算概率；同种赐福只能佩戴一件，因此最多生效一次。
- **不受抢夺（Looting）影响。**
- **不受时运（Fortune）影响。**
- 代码不读取 `Looting`、`Fortune` 或工具附魔。
- 幸运属性来自原版 `minecraft:generic.luck`（幸运药水等）；负幸运可以降低概率，最低为 0。
- 生存模式、非旁观、非假人、非创造模式才触发。
- 击杀需要由玩家造成或玩家发射的弹射物造成；宠物击杀不计数。
- 默认允许被动生物，默认禁止 PvP 击杀（均可配置）。
- 被取消的方块破坏事件不会触发；黑名单标签见下文。

### 梦魇质

- **9 个梦魇碎片**在工作台按 3×3 合成 **1 个梦魇质**。
- 梦魇质可放入梦魇祭坛的燃料槽，每个自动转化为 **10 点梦魇值**（与碎片 1 点/个等价）。
- 燃料槽中的梦魇碎片/梦魇质放入后会自动转化为梦魇值并储存，无需等待开始锻造；储量上限 **640**。容量满时超出部分留在燃料槽，待锻造消耗出空间后自动继续转化。
- 该燃料值可供下一次锻造按配方 `fragment_cost` 使用；祭坛被破坏时，剩余梦魇值**优先按每 10 点兑换 1 个梦魇质**掉出（每 64 个一组），不足 10 点的余数才以梦魇碎片形式掉出。

### 一级赐福回收

以下 5 件一级赐福可在**工作台**中分解：

| 一级赐福 | 回收产物 |
| --- | --- |
| 月华护符 | 4 梦魇碎片 |
| 血月护腕 | 4 梦魇碎片 |
| 暮色护符 | 4 梦魇碎片 |
| 梦沙袋 | 4 梦魇碎片 |
| 荆棘护腕 | 4 梦魇碎片 |

- 使用无序合成，1 件一级赐福 → 4 个梦魇碎片。
- 仅限一级赐福；二级/三级与压制赐福不能回收。

## 赐福饰品

赐福分为两类，都只能放入赐福槽：

- **压制赐福**：不提供属性，只压制一项诅咒。
- **属性/功能赐福**：不压制诅咒，提供属性与一个功能性效果。

**同种赐福只能佩戴一件**：正常放入时会被 `canEquip` 拒绝；通过命令等方式塞入的重复项，会在最多 1 秒内被服务器强制弹出并退回背包。

### 压制赐福

| 赐福 | 压制诅咒 | 等级 |
| --- | --- | --- |
| 佑命 | 生命回复上限 | 三级 |
| 砺锋 | 伤害衰减 | 三级 |
| 安眠 | 睡眠梦魇 | 三级 |
| 定知 | 出生点限制 | 三级 |
| 醒识 | 清醒双倍受伤 | 三级 |
| 晓理 | 精神失常 | 三级 |
| 明视 | 黑暗侵蚀 | 三级 |

### 属性/功能赐福

| 赐福 | 等级 | 属性/功能 |
| --- | --- | --- |
| 月华护符 | 一级 | +1 护甲，+0.005 移动速度 |
| 血月护腕 | 一级 | +1 攻击伤害 |
| 暮色护符 | 一级 | +0.5 护甲 |
| 梦沙袋 | 一级 | +1 幸运 |
| 荆棘护腕 | 一级 | +0.5 攻击伤害 |
| 余烬王冠 | 二级 | +2 护甲，+0.5 护甲韧性；抗火 |
| 潮汐吊坠 | 二级 | +4 最大生命值；水下呼吸 |
| 裂隙之瞳 | 二级 | +0.01 移动速度；夜视 |
| 守夜提灯 | 二级 | +2 护甲；抗性提升 I |
| 空壳护符 | 二级 | +2 攻击伤害，+0.5 击退抗性 |
| 月影斗篷 | 二级 | +2 护甲，+0.01 移动速度；缓降 |
| 血契指环 | 二级 | +4 最大生命值，+1.5 攻击伤害；生命恢复 |
| 深渊王冠 | 三级 | +6 护甲，+3 护甲韧性，+8 最大生命值；抗性提升 I |
| 虚空护手 | 三级 | +5 攻击伤害，+0.8 攻击速度；力量 I |
| 命运骰子 | 三级 | +2 幸运，+0.01 移动速度；20% 闪避，5 秒冷却 |

- 压制赐福不改变面板属性；属性/功能赐福不压制任何诅咒。
- 三个赐福槽可以在两类之间自由混搭。
- 明视仍提供 **+5% 梦魇碎片概率**。
- 七件压制赐福全部为**三级饰品**，是七种诅咒对应的最终压制件。
- 属性/功能赐福分一至三级；赐福瓶只产出一级饰品。

## 三槽取舍

不再存在“三件赐福是否强于核心”的属性审计。现在的平衡点是七项诅咒、二十二件赐福和三个槽位：

- 想安全度过夜晚：带安眠。
- 想正常回血：带佑命。
- 想正常打怪：带砺锋。
- 想保存出生点：带定知。
- 想避免清醒时被秒：带醒识。
- 想下矿/夜间探索：带明视。
- 想长期不睡：带晓理。
- 想补属性/功能：带余烬王冠、潮汐吊坠、裂隙之瞳、守夜提灯、空壳护符、深渊王冠、虚空护手或命运骰子，但对应诅咒不会因此失效。

## 终焉之果（开发者调试饰品）

- 物品 ID：`nightmare_core:final_fruit`，显示在创造模式物品栏的 Nightmare Core 页签中。
- **没有合成配方**，也不属于 22 件祭坛饰品；仅用于开发、调试或演示。
- 可装备到标准 Curios **护符槽（`charm`）** 或 **赐福槽（`blessing`）**；从 Curios 界面放入，不能作为装饰外观佩戴，也不能放入梦魇槽。为了让它能使用标准护符槽，本模组的玩家槽位绑定补充了 `charm`（整合包已有护符槽时不会重复增加槽位）。
- 为避免 Curios 的“右键自动装备”抢先消耗右键，终焉之果关闭了右键自动装备；请从 Curios 界面拖入。
- **默认压制全部七重诅咒。** 手持终焉之果（主手或副手均可）按住 **Shift 再右键** 会打开「终焉之果」配置界面：
  - 每行一个诅咒；绿色 `[已压制]` 表示压制，红色 `[生效]` 表示不压制。
  - 点击行即可切换；鼠标悬停可查看该诅咒的具体效果。
  - 「全部压制」「全部解除」可一次修改七项；「完成」或 `Esc` 关闭界面。
  - 顶部显示当前已压制数量（例如 `已压制 5 / 7`）。
  - 每次点击由服务端校验玩家、菜单归属与手持物品；客户端只发送按钮编号，不能伪造 NBT。修改会立即同步回界面，并在关闭后刷新玩家背包中的物品数据。
- 选择按**单个物品**保存：NBT 整型键 `SuppressedCurses` 是七重诅咒的位掩码（按 `CurseType` 枚举顺序，每位对应一项）。旧物品或缺少该键的物品视为全部压制；非整数数据回退为全部压制，未知高位会被忽略。
- **多件叠加**：同时佩戴多件终焉之果时，各件的压制范围取并集；任意一件压制某诅咒，该诅咒就不生效。取下一件后若没有其他终焉之果压制它，对应诅咒立即恢复。
- 未佩戴梦核时没有诅咒生效，因此也无可压制的对象。放入赐福槽的终焉之果仍遵循赐福槽规则：未佩戴梦核时赐福槽收起，物品退回背包；放入护符槽则不需要梦核。
- 工具提示会显示「开发者调试饰品」、两个可用槽位、默认行为、当前物品的逐项压制列表（按住 Shift 展开效果）、配置方式与无配方说明。

## 梦核依赖

未佩戴梦魇之核时：

- 所有赐福饰品无法装备（包括新增强力赐福）。
- 梦魇棱镜、归梦锚等本模组工具无法使用。
- 本模组攻击性内容无法使用。

**余烬之刃除外**：即使没有佩戴梦核，也可以正常作为武器/物品使用。梦核本身也可以正常拾取和装备。

终焉之果是调试饰品而非赐福：放在护符槽时不要求梦核；放在赐福槽时若没有梦核，会随该槽位收起并退回背包。

玩家只能从中选三项，其余诅咒必须用玩法手段承受。

## 特殊道具

### 梦魇棱镜

- 揭示周围 24 格内所有敌对生物（实现为 `Enemy`），使其发光 20 秒。
- 成功发现目标后冷却 60 秒；附近没有目标时只冷却 5 秒。
- 不消耗耐久，可重复使用。
- 合成：2 梦魇碎片 + 2 紫水晶碎片 + 1 玻璃。

### 归梦锚

- 潜行使用：绑定当前位置（维度 + 坐标 + 朝向）。
- 普通使用：回到绑定位置。
- 只能在同一维度内生效；落点被阻挡时会拒绝传送。
- 每次传送消耗 1 点耐久（共 8 点），并有 10 秒冷却。
- 合成：3 梦魇碎片 + 1 指南针 + 1 黑曜石。

### 余烬之刃

- 生存模式解除梦魇之核的**唯一**手段。
- 对梦魇之核使用：直接把核心从梦魇槽中切下并放回背包；背包满时掉落在脚下。
- 每次成功使用消耗 **64 点耐久**，并对使用者造成 **6 点魔法伤害**；共 512 点耐久，约可切 8 次。没有核心时不消耗。
- 本身可作为武器：基础总伤害 **8**（略强于钻石剑的 7），攻击速度 1.6，介于钻石与下界合金剑之间；可附魔。
- 合成：3 梦魇碎片 + 1 铁剑 + 1 烈焰粉。

### 梦魇遭遇

佩戴梦魇之核上床睡觉时，有 **10%** 概率触发诅咒 1：在床周围生成 **1–6 只随机梦魇**。只在非和平难度生成，每次上床判定一次；佩戴**安眠**时不会生成。

五种梦魇已分别注册为独立实体：

| 实体 ID | 名称 | 机制 | 生成权重 | 当前模型 |
| --- | --- | --- | ---: | --- |
| `rift_nightmare` | 梦魇之眸 | 距离 >4 格时发射慢速无重力弹射物，近距离近战 | 30% | GeckoLib「梦魇之眸」模型 |
| `ashen_nightmare` | 梦魇之颅 | 近战重击，基础生命 ×1.6，伤害 ×1.4，每 2 秒一击 | 25% | GeckoLib「寄生体 Parasitic Pod v2」模型 |
| `vigil_nightmare` | 梦魇之影 | 近战，移速 ×1.5；无附魔武器伤害 -40% | 20% | GeckoLib「暗影」模型 |
| `hollow_nightmare` | 梦魇之手 | 近战，攻击附加中毒或凋灵 | 20% | GeckoLib「断手」模型 |
| `tidal_nightmare` | 梦魇之心 | 无法移动；存活时 16 格内其他梦魇免疫伤害 | 5% | GeckoLib「Crimson Flesh Organism」模型 |

基础属性仍然允许通过 `nightmares.*` 统一配置；默认值与原版僵尸一致：

- 最大生命值：**20**。
- 攻击伤害：简单/普通/困难均为 **3**。
- 移动速度属性：**0.23**。
- 跟随范围：**35**。
- 护甲：**2**。
- 上述生命/伤害/移速倍率会在基础配置之上应用。
- 永久存在、会主动锁定入睡的玩家。
- 击败后清除原版僵尸掉落，**必定掉落 1–2 个梦魇碎片 + 1–2 个该类型专属材料**，有 **5%** 概率直接掉落对应的属性/功能赐福，并有 **10%** 概率额外掉落 1 个赐福瓶。
- 梦魇不会触发普通碎片掉落判定，避免双倍掉落。

### 自然生成与月相

只有**佩戴梦魇之核**的玩家会触发梦魇自然生成：

- 仅在夜间、非和平难度、玩家非旁观模式时判定。
- 默认每 **200 tick（10 秒）**判定一次，每次 **15%** 概率尝试生成。
- 每次触发会随机生成 **1–6 只随机梦魇**（受附近上限约束）。
- 生成在玩家周围 **12–32 格**的地表，最多允许附近存在 **6 只**梦魇。
- 生成时会直接锁定该玩家。
- 玩家未佩戴梦核时不会自然生成。

月相会提高指定梦魇的权重（默认倍率 **5.0**）：

| 月相 | 月相名称 | 提高权重 |
| ---: | --- | --- |
| 0 | 满月 | 梦魇之眸 |
| 1 | 亏凸月 | 梦魇之颅 |
| 2 | 下弦月 | 梦魇之影 |
| 3 | 残月 | 梦魇之手 |
| 4 | 新月 | 梦魇之心 |
| 5 | 蛾眉月 | 梦魇之手 |
| 6 | 上弦月 | 梦魇之影 |
| 7 | 盈凸月 | 梦魇之颅 |

#### 碰撞箱修复

0.8.9 中出现的两种碰撞箱不是两个实体：

- 当时 `rift_nightmare` 的实体类型注册尺寸仍是僵尸的 `0.6×1.95`，部分实体没有及时刷新尺寸。
- 0.8.10 把 `rift_nightmare` 的注册尺寸直接改为 `0.8×0.8`，并在构造和每 tick 检查时调用 `refreshDimensions()`。
- 0.8.36 再次修正：梦魇之眸为 **1.0×1.0×1.0**（模型偏移 −0.25、眼高 0.5）；梦魇之心与梦魇之颅为 **0.6×1.0×0.6**（高 1.0，眼高 0.5 / 0.65）；旧存档中的对应实体会因注册尺寸变更及 tick 刷新自动采用新尺寸。

### 自定义模型与动画

**梦魇之眸**（`rift_nightmare`）使用重置后的 `riven_eyeball` 模型：

- 模型：`assets/nightmare_core/geo/nightmare_eye.geo.json`（源文件 `riven_eyeball.geo.json`）
- 纹理：`assets/nightmare_core/textures/entity/nightmare_eye.png`
- 动画：`assets/nightmare_core/animations/nightmare_eye.animation.json`（源文件 `riven_eyeball.animation.json`）
- 模型类：`NightmareEyeGeoModel`
- 渲染器：`NightmareEyeGeoRenderer`
- 动画：
  - `glare`：远程凝视攻击
  - `bite`：近战啃咬攻击
  - `move`：移动与待机循环
- 原始 `riven_eyeball.animation.json` 使用完整键名，已统一规范为 GeckoLib 控制器使用的短名 `glare` / `bite` / `move`。
- 使用 GeckoLib 4.8.3 驱动；五种梦魇现已全部使用 GeckoLib 模型，僵尸占位渲染器已移除。
- 近距离时梦魇之眸改用近战 AI，并触发 `bite`；距离较远时触发 `glare` 并发射弹射物。
- 0.8.10 已重新复制模型、纹理和动画资源，并通过 GeckoLib `GeoModel` + `GeoEntityRenderer` 加载。

**梦魇之颅**（`ashen_nightmare`）使用「寄生体 Parasitic Pod v2」模型（0.8.25 起）：

- 模型：`assets/nightmare_core/geo/nightmare_skull.geo.json`（源文件 `parasitic_pod_v2.geo.json`，51 根骨骼 / 294 个立方体）
- 纹理：`assets/nightmare_core/textures/entity/nightmare_skull.png`（128×128，源文件 `parasitic_pod.png`）
- 动画：`assets/nightmare_core/animations/nightmare_skull.animation.json`（源文件 `parasitic_pod_v2.animation.json`）
- 模型类：`NightmareSkullGeoModel`；渲染器：`NightmareSkullGeoRenderer`
- 动画：
  - `idle`：站立呼吸、血口脉动与骨刺蠕动（2.4 秒循环）
  - `walk`：八足交替行走（0.8 秒循环）；实体移动时由 `state.isMoving()` 自动切换
  - `attack`：飞扑普通攻击（1.0 秒，单次）；`doHurtTarget` 命中时通过 `skull_attack` 触发
- 原始动画键名 `animation.parasitic_pod.idle` / `.walk` / `.attack` 已统一改为 GeckoLib 控制器使用的短名 `idle` / `walk` / `attack`。
- 预览图：`design/nightmare_skull_preview.png`（Blockbench 导出的 7 视图与动画帧自检图）。

**梦魇之心**（`tidal_nightmare`）使用「Crimson Flesh Organism / 绯红血肉静态生物」模型（0.8.27 起）：

- 模型：`assets/nightmare_core/geo/nightmare_heart.geo.json`（源文件 `crimson_flesh_organism.geo.json`，6 根骨骼 / 40 个立方体）
- 主纹理：`assets/nightmare_core/textures/entity/nightmare_heart.png`（512×512）
- 自发光纹理：`assets/nightmare_core/textures/entity/nightmare_heart_e.png`（512×512；仅发光脓泡像素不透明，由 `NightmareHeartGlowLayer` 以 `RenderType.eyes` 叠加）
- 动画：`assets/nightmare_core/animations/nightmare_heart.animation.json`（源文件 `crimson_flesh_organism.animation.json`）
- 模型类：`NightmareHeartGeoModel`；渲染器：`NightmareHeartGeoRenderer`；发光层：`NightmareHeartGlowLayer`
- 动画：`idle`（4.0 秒循环，呼吸起伏与发光脓泡跳动）；原始键名 `animation.crimson_flesh_organism.idle` 已改为 `idle`
- 预览图：`design/nightmare_heart_preview.png`

**梦魇之影**（`vigil_nightmare`）使用 GeckoLib 暗影模型（0.8.28 起）：

- 模型：`assets/nightmare_core/geo/nightmare_shadow.geo.json`（源文件 `v1.geo.json`，21 根骨骼 / 106 个立方体）
- 纹理：`assets/nightmare_core/textures/entity/nightmare_shadow.png`（64×64，源文件 `v1.png`）
- 动画：`assets/nightmare_core/animations/nightmare_shadow.animation.json`（源文件 `v1.animation.json`）
- 模型类：`NightmareShadowGeoModel`；渲染器：`NightmareShadowGeoRenderer`
- 动画：`idle`（3.6 秒循环）、`walk`（1.6 秒循环，移动时由 `state.isMoving()` 切换）、`attack`（1.45 秒，命中时由 `shadow_attack` 触发）、`hurt`（0.74 秒，受击时由 `shadow_hurt` 触发）
- 模型原始高度约 3.54 格；0.8.28 按 0.55 倍缩放（约 1.95 格高），0.8.29 放大 1.5 倍至 **0.825 倍**（约 2.92 格高、约 1.20 格宽）；实体碰撞箱仍为僵尸尺寸（0.6×1.95），未随模型放大

**梦魇之手**（`hollow_nightmare`）使用 GeckoLib「用手指走路的露骨断手」模型（0.8.30 起）：

- 模型：`assets/nightmare_core/geo/nightmare_hand.geo.json`（源文件 `v1.geo.json`，20 根骨骼 / 67 个立方体）
- 纹理：`assets/nightmare_core/textures/entity/nightmare_hand.png`（128×128，源文件 `v1.png`）
- 动画：`assets/nightmare_core/animations/nightmare_hand.animation.json`（源文件 `v1.animation.json`）
- 模型类：`NightmareHandGeoModel`；渲染器：`NightmareHandGeoRenderer`（按导出尺寸 1:1 渲染）
- 动画：`idle`（3.2 秒循环）、`walk`（1.04 秒循环，移动时由 `state.isMoving()` 切换）、`attack`（1.6 秒，命中时由 `hand_attack` 触发）、`hurt`（0.56 秒，受击时由 `hand_hurt` 触发）
- 至 0.8.30，五种梦魇全部使用 GeckoLib 模型；原 `NightmareRenderer` 僵尸占位渲染器已删除。

### 撕咬时序与飞行

- 撕咬动画和音效在攻击开始时触发，实际伤害延后 **10 tick（0.5 秒）**结算，使撕咬动作/声音比命中提前约 0.5 秒。
- 梦魇之眸脱离重力，使用飞行寻路，可以真正上下飞行，而不是固定悬浮在某个高度。
- 无目标时保持在约 1 格高度；锁定目标后会跟随目标高度，在脚下地面上方 **0.5–2 格**范围内升降。
- 0.8.36 起碰撞箱改为 **1.0×1.0×1.0 格**（宽 1.0、高 1.0、碰撞底面 1.0×1.0）；`NightmareEyeGeoRenderer` 模型 Y 偏移改为 **−0.25 格**，使约 1.06 格高的眼球在箱内垂直居中。僵尸硬编码的眼高 1.74 格已由 `getStandingEyeHeight` 覆写为 **0.5 格**（虹膜中心，弹射物与视线从模型眼睛处发出）。
- 其余四种梦魇仍保持地面移动。

### 梦魇弹射物

- 远程攻击不再使用原版箭矢，而是无重力、慢速的梦魇弹射物。
- 纹理：`assets/nightmare_core/textures/entity/nightmare_projectile.png`
- 默认初速度 `0.22` 格/tick，不会被重力下坠；命中实体或方块后消失，最长存在 200 tick。
- 伤害与初速度分别由 `nightmares.eyeProjectileDamage` 和 `nightmares.eyeProjectileSpeed` 配置。
- 默认伤害为 `3.0`，不再随难度自动变化；需要难度差异时请直接调整配置。

### 梦魇之眸音效

| 音效事件 | 文件 | 触发 |
| --- | --- | --- |
| `nightmare_eye_glare` | `sounds/nightmare_eye_glare.ogg` | 远程凝视攻击 |
| `nightmare_eye_bite` | `sounds/nightmare_eye_bite.ogg` | 近战啃咬命中 |
| `nightmare_eye_hurt` | `sounds/nightmare_eye_hurt.ogg` | 受击 |
| `nightmare_eye_death` | `sounds/nightmare_eye_death.ogg` | 死亡 |
| `nightmare_eye_idle` | `sounds/nightmare_eye_idle.ogg` | 待机环境音 |

- 原始素材为 `凝视攻击.mp3`、`啃咬攻击.mp3`、`受击.mp3`、`死亡.mp3`、`待机.mp3`，已转为单声道 OGG Vorbis。
- 音效字幕位于 `zh_cn.json` / `en_us.json` 的 `subtitles.nightmare_core.*`。

### 梦魇之颅音效

| 音效事件 | 文件 | 触发 |
| --- | --- | --- |
| `nightmare_skull_idle` | `sounds/nightmare_skull_idle.ogg` | 待机环境音 |
| `nightmare_skull_attack` | `sounds/nightmare_skull_attack.ogg` | 近战攻击命中 |
| `nightmare_skull_hurt` | 复用 `nightmare_skull_attack.ogg` | 受击 |
| `nightmare_skull_death` | 复用 `nightmare_skull_attack.ogg` | 死亡 |

- 原始素材为 `待机.mp3`（待机）与 `攻击.mp3`（攻击），均为 3.02 秒、48 kHz 立体声；已转为 44.1 kHz 单声道 OGG Vorbis（96 kbps）。
- 梦魇之颅不再使用原版僵尸的音效；攻击音效与 `skull_attack` 飞扑动画在同一 tick 触发。

### 梦魇之心音效

| 音效事件 | 文件 | 触发 |
| --- | --- | --- |
| `nightmare_heart_idle` | `sounds/nightmare_heart_idle.ogg` | 待机环境音 |
| `nightmare_heart_hurt` | 复用 `nightmare_heart_idle.ogg` | 受击 |
| `nightmare_heart_death` | 复用 `nightmare_heart_idle.ogg` | 死亡 |

- 原始素材为 `待机.mp3`（8.05 秒、44.1 kHz 立体声），已转为 44.1 kHz 单声道 OGG Vorbis（约 90 kbps）。
- 梦魇之心不再使用原版僵尸音效；没有单独的攻击音效（该变体无法移动，主要依靠光环）。

### 梦魇之影音效（无声）

- 梦魇之影**不播放任何音效**：`getAmbientSound` / `getHurtSound` / `getDeathSound` 均返回 `null`，`getSoundVolume()` 返回 `0.0`，并重写 `playSound`（两个重载）与 `playStepSound` 为空操作。
- 因此待机、受击、死亡、攻击、脚步声都不会发出声音，也不依赖原版僵尸音效。

### 梦魇之手音效（原版蜘蛛）

| 触发 | 原版音效事件 |
| --- | --- |
| 待机环境音 | `SoundEvents.SPIDER_AMBIENT` |
| 受击 | `SoundEvents.SPIDER_HURT` |
| 死亡 | `SoundEvents.SPIDER_DEATH` |
| 脚步 | `SoundEvents.SPIDER_STEP`（0.15 音量，与蜘蛛一致） |

- 直接引用原版 `minecraft:entity.spider.*` 音效，不新增音频文件；攻击命中没有独立音效（与原版蜘蛛一致）。

### 名称与村民

- 梦魇不再设置自定义名称，也不会渲染名称标签。
- 梦魇的 AI 不会主动把村民或流浪商人设为目标；即使村民进入攻击范围也不会被主动追击。
- 其他目标（玩家、铁傀儡、普通敌对生物等）行为不变。

### 刷怪蛋

五种梦魇各自有刷怪蛋，可在创造模式物品栏或 `/give` 获取：

| 刷怪蛋 | 生成实体 |
| --- | --- |
| 梦魇之眸刷怪蛋 | `rift_nightmare` |
| 梦魇之颅刷怪蛋 | `ashen_nightmare` |
| 梦魇之影刷怪蛋 | `vigil_nightmare` |
| 梦魇之手刷怪蛋 | `hollow_nightmare` |
| 梦魇之心刷怪蛋 | `tidal_nightmare` |

### 阳光灼烧

- 梦魇暴露在阳光下（白天 + 能看到天空）时，每秒损失 **30% 最大生命值**。
- 这是魔法伤害，**不受抗火影响**；默认为 30%，可通过配置调整。
- 伤害可以致死。梦魇在阴影、夜晚或室内不会受到阳光伤害。

### 梦魇专属材料

| 梦魇 | 专属材料 | 对应赐福 |
| --- | --- | --- |
| 梦魇之颅 | 颅骨片 | 余烬王冠 |
| 梦魇之心 | 无名血 | 潮汐吊坠 |
| 梦魇之眸 | 瞳齿 | 裂隙之瞳 |
| 梦魇之影 | 灰影 | 守夜提灯 |
| 梦魇之手 | 断指 | 空壳护符 |

材料只由对应梦魇掉落，每只必掉 1–2 个；另有 5% 概率直接掉落对应**一级赐福**。

### 赐福瓶

- 右键使用，消耗 1 个，随机获得一件**一级饰品**（5 件一级属性饰品：月华护符、血月护腕、暮色护符、梦沙袋、荆棘护腕）。
- 只由梦魇掉落，无合成配方。
- 背包满时奖励会掉落在脚下。

### 梦魇祭坛

新增工作方块 **梦魇祭坛**（`nightmare_core:nightmare_forge`），用于锻造全部 22 件饰品。

- 合成：4 梦魇碎片 + 2 瞳齿 + 4 石头 + 1 工作台。
- 用镐挖掘，掉落自身。
- 右键打开 GUI：左侧燃料槽与竖直燃料罐、中央 3×3 材料槽、右侧产物槽及产物切换按钮；右上角显示梦魇值 `当前/640`。
- 燃料槽接受**梦魇碎片**或**梦魇质**：碎片自动转化为 **1 点梦魇值/个**，梦魇质自动转化为 **10 点/个**；手动放入、shift 点击或漏斗输入都会立即转化。
- 梦魇值储量上限为 **640**。容量不足时只转化能放下的数量，剩余物品留在燃料槽，每次 `tick` 及后续放入时自动重试转化。
- 左侧燃料罐按 `储量/640` 从下向上填充（使用新贴图里的渐变填充精灵），悬停显示「梦魇值：当前 / 640」。
- 每次锻造按配方的 `fragment_cost`（16/32/64）从梦魇值储备中扣除；不再在合成时临时从燃料槽取物。
- 每个配方有独立的锻造时长 `forge_time`（游戏刻，20 刻 = 1 秒；默认 100 刻 = 5 秒，允许 1–72000 刻）。进度按**当前选中产物配方**的时长推进，完成时消耗材料与对应数量的梦魇值。内置 22 个配方均显式使用 `forge_time: 100`，保持原来的 5 秒。
- 1.0.2 起，每个材料条目可要求多个物品（单格堆叠，数量 1–64；缺省为 1）。输入格必须实际拥有足够数量；匹配会为每个配方材料分配一个不同的非空输入槽，并按匹配结果扣除相应数量。多余的材料留在原槽，不会消耗；内置 22 个配方仍全部为 1 个。
- 1.1.0 起，每次 `tick` 会找出所有匹配当前 3×3 输入的配方（不考虑燃料和产物槽），按配方 ID 字典序稳定排序。仅一个候选时自动采用并立即开始（保持旧行为）；有多个候选时必须先选择产物，等待期间不推进进度、不消耗材料或燃料。
- 当产物槽为空且存在候选时，槽内直接显示产物预览：尚未选择时显示第一个候选并压暗，下方页码显示「选择」；选定后显示当前产物并显示 `1/3` 等序号。产物槽下方有左右箭头用于切换产物；悬停产物槽可查看产物名称、所需梦魇值和锻造时长。
- 切换产物会立即重置进度；选中后才开始锻造。选择在连续锻造中保留：一次锻造后若仍有足够输入且该配方仍匹配，会继续使用同一产物。输入耗尽、被替换为不匹配的物品，或数据包重载后不再匹配时，会清除选择；此时若只剩唯一候选，会自动采用它。
- 输入材料改变、手动切换产物、燃料不足或输出无法容纳产物时，当前进度会重置；剩余材料与产物不会提前扣除/发放。燃料或输出暂时不足时已选产物不会被清掉，条件恢复后从 0 进度继续。
- 当前选中的配方 ID、进度与当前时长写入 `BlockEntity` 的 NBT（`SelectedRecipe`；旧存档没有该键时回退读取 `ActiveRecipe`），重新进入世界后继续。候选数量与选中序号通过菜单数据槽同步给客户端。
- 工作方块会掉落内部所有物品；未用完的储存梦魇值**优先转化为梦魇质**掉落（每 10 点 → 1 个梦魇质，每 64 个一组），不足 10 点的余数以梦魇碎片形式掉落。燃料槽里尚未转化的物品仍按原样作为物品掉落。

#### 饰品等级与逐级晋升

| 等级 | 饰品 | 每次锻造碎片 |
| --- | --- | ---: |
| 一级 | 月华护符、血月护腕、暮色护符、梦沙袋、荆棘护腕 | 16 |
| 二级 | 余烬王冠、潮汐吊坠、裂隙之瞳、守夜提灯、空壳护符、月影斗篷、血契指环 | 32 |
| 三级 | 7 件压制赐福（佑命、砺锋、醒识、定知、安眠、晓理、明视）、深渊王冠、虚空护手、命运骰子 | 64 |

- 所有 22 件饰品都改为祭坛配方，旧的普通工作台配方已移除。
- 一级饰品直接锻造；二级配方消耗对应的一级饰品；三级配方消耗对应的二级饰品。
- 七件压制赐福全部是三级，不能再从赐福瓶或直接掉落获得。
- 材料仍来自梦魇掉落与对应原版材料；**梦魇之核**不在此列，仍然没有合成配方。
- 赐福瓶只产出 5 件一级饰品，不会直接开出二级/三级饰品。
- 物品提示会显示 `一级/二级/三级饰品`。

#### JEI 与 KubeJS

- 可选前置 JEI 15.20.0+。
- 新增 **梦魇祭坛锻造** 分类，显示 3×3 材料、所需梦魇碎片数量和产物。0.8.32 起燃料提示在燃料槽下方绘制（背景 110×78）；0.8.33 修正背景纹理 UV，改用 `drawableBuilder(...).setTextureSize(110, 78)` 以图片实际尺寸采样，背景按 1:1 显示，槽位框线与 JEI 槽位对齐；0.8.34 起使用新提供的 110×78 JEI 背景（底部带文本框），燃料提示改为在文本框内单行居中（`x=55, y=58`），英文缩短为 `Fuel: %s fragments` 以避免换行溢出。
- 1.0.1 起，JEI 产物槽悬停提示显示「锻造时长：X 刻（Y 秒）」。
- 1.0.4 起，JEI 输入材料槽所需数量大于 1 时，在槽位右下角直接绘制白色数字角标（与原版物品堆叠数量同样的位置、阴影和样式）；不再追加「所需数量：N」的悬停文字。数量为 1 时省略数字。
- 同一组输入存在多个 `nightmare_core:forging` 配方时，JEI 仍按独立配方页面展示；祭坛内则合并为可切换的候选产物，切换顺序按配方 ID 字典序排列。
- 梦魇祭坛方块作为该分类的催化剂显示。
- 可选 KubeJS 2001.6.5+（需要 Architectury/Rhino）。
- 已注册 `nightmare_core:forging` 的 KubeJS schema，可这样添加配方：

```js
ServerEvents.recipes(event => {
  event.recipes.nightmare_core.forging(
    ['3x minecraft:iron_ingot', '2x minecraft:gold_ingot'],
    16,
    'minecraft:diamond_sword',
    100
  )
})
```

材料数组中的 `'3x minecraft:iron_ingot'` 表示单格需要 3 个物品；也可以写 `Item.of('minecraft:iron_ingot', 3)`。不写数量时默认为 1；数量会被钳制到 1–64，且输入格必须能容纳该数量。第四个参数 `forge_time` 可选，单位为游戏刻（20 刻 = 1 秒）；省略时默认 100 刻。旧的无数量写法与三参数调用完全兼容，已有脚本无需修改。第四参数小于 1 或大于 72000 时，`NightmareForgeRecipe` 会分别钳制到 1 刻或 72000 刻。

给同一组 `ingredients` 写多个产物不同的配方，祭坛就会把它们作为候选产物：玩家输入材料后需先在产物槽下方用左右箭头选择，选中后才开始锻造。候选的 `fragment_cost` 与 `forge_time` 可以各不相同，悬停产物槽可查看。

## 获取方式

### 梦魇之核

**无合成配方。** 默认在玩家第一次使用床时于床边掉落；可通过 `nightmare_core.giveCoreOnFirstSleep` 关闭。

### 赐福与特殊道具

22 件饰品现在通过梦魇祭坛消耗材料与梦魇碎片锻造；工具（余烬之刃、梦魇棱镜、归梦锚）仍使用普通工作台配方。

### 终焉之果（调试）

**无合成配方，也没有配方书解锁。** 仅用于开发与测试；可在创造模式物品栏的 Nightmare Core 页签中取出，或使用命令：

```mcfunction
/give @s nightmare_core:final_fruit
```

## 配置

路径：`config/nightmare_core-common.toml`

| 配置项 | 默认 | 说明 |
| --- | ---: | --- |
| `fragment_drops.enableFragmentDrops` | true | 碎片掉落总开关 |
| `fragment_drops.baseChancePercent` | 5.0 | 基础概率（百分比） |
| `fragment_drops.chancePerLuckLevel` | 5.0 | 每级幸运增加的概率 |
| `fragment_drops.charmBonusPercent` | 5.0 | 明视额外增加的概率 |
| `fragment_drops.minFragments` | 1 | 单次成功最少数量 |
| `fragment_drops.maxFragments` | 3 | 单次成功最多数量 |
| `fragment_drops.dropFromMobs` | true | 击杀掉落开关 |
| `fragment_drops.dropFromBlocks` | true | 破坏方块掉落开关 |
| `fragment_drops.allowPassiveMobs` | true | 被动生物是否计数 |
| `fragment_drops.allowPlayerKills` | false | PvP 击杀是否计数 |
| `nightmare_core.keepCoreOnDeath` | true | 死亡时保留核心 |
| `nightmare_core.giveCoreOnFirstSleep` | true | 第一次睡觉时在床边给予梦核 |
| `nightmares.sleepSpawnChancePercent` | 10.0 | 佩戴核心入睡时生成梦魇的概率 |
| `nightmares.blessingBagChancePercent` | 10.0 | 梦魇掉落赐福瓶的概率 |
| `nightmares.naturalSpawnEnabled` | true | 是否启用佩戴梦核时的自然生成 |
| `nightmares.naturalSpawnIntervalTicks` | 200 | 自然生成判定间隔 |
| `nightmares.naturalSpawnChancePercent` | 15.0 | 每次判定的生成概率 |
| `nightmares.naturalSpawnMinDistance` | 12.0 | 距玩家最小生成距离 |
| `nightmares.naturalSpawnMaxDistance` | 32.0 | 距玩家最大生成距离 |
| `nightmares.naturalSpawnMaxNearby` | 6 | 附近梦魇数量上限 |
| `nightmares.moonFavoredMultiplier` | 5.0 | 月相指定梦魇的权重倍率 |

每个梦魇在 `[nightmares.<id>]` 下有独立配置：

| 段 | 生命 | 伤害（简单/普通/困难） | 攻击间隔 | 移速 | 跟随 | 护甲 | 权重 | 阳光伤害 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| `nightmares.eye` | 20 | 3 / 3 / 3 | 20 | 0.23 | 35 | 2 | 30 | 30% |
| `nightmares.skull` | 32 | 4.2 / 4.2 / 4.2 | 40 | 0.23 | 35 | 2 | 25 | 30% |
| `nightmares.shadow` | 20 | 3 / 3 / 3 | 20 | 0.345 | 35 | 2 | 20 | 30% |
| `nightmares.heart` | 20 | 3 / 3 / 3 | 20 | 0.0 | 35 | 2 | 5 | 30% |
| `nightmares.hand` | 20 | 3 / 3 / 3 | 20 | 0.23 | 35 | 2 | 20 | 30% |

每个变体共用字段：`health`、`attackDamageEasy`、`attackDamageNormal`、`attackDamageHard`、`attackIntervalTicks`（两次近战攻击最短间隔，20 tick = 1 秒）、`movementSpeed`、`followRange`、`armor`、`spawnWeight`、`sunlightDamagePercent`。

额外机制配置：

| 配置项 | 默认 | 说明 |
| --- | ---: | --- |
| `nightmares.eyeRangedDistance` | 4.0 | 梦魇之眸远程射击最小距离 |
| `nightmares.eyeRangedCooldownTicks` | 30 | 梦魇之眸远程射击间隔 |
| `nightmares.eyeProjectileDamage` | 3.0 | 梦魇之眸弹射物伤害 |
| `nightmares.eyeProjectileSpeed` | 0.22 | 梦魇之眸弹射物初速度（格/tick） |
| `nightmares.shadowDamageReductionPercent` | 40.0 | 梦魇之影对无附魔武器的减伤 |
| `nightmares.heartAuraRadius` | 16.0 | 梦魇之心保护周围梦魇的半径 |
| `nightmares.handEffectDurationTicks` | 100 | 梦魇之手中毒/凋灵持续时间 |
| `curses.health_cap.defaultPercent` | 10.0 | 第2诅咒：0 级生命回复上限（%） |
| `curses.health_cap.levelsPerIncrement` | 20 | 第2诅咒：每多少级提升一次 |
| `curses.health_cap.incrementPercent` | 10.0 | 第2诅咒：每次提升的上限（%） |
| `curses.health_cap.maxPercent` | 90.0 | 第2诅咒：最高回复上限（%） |
| `curses.damage.threshold` | 5.0 | 第3诅咒：伤害阈值 |
| `curses.damage.reductionPercent` | 20.0 | 第3诅咒：超过阈值后的削减比例（%） |
| `curses.spawn_point.hostileRadius` | 16.0 | 第4诅咒：敌对生物检测范围（格） |
| `curses.darkness.triggerSeconds` | 5.0 | 第6诅咒：低亮度触发时间（秒） |
| `curses.darkness.damagePercentPerSecond` | 20.0 | 第6诅咒：触发后每秒伤害（最大生命值%） |
| `curses.insanity.days` | 7.0 | 第7诅咒：多少天不睡触发精神失常 |

1.1.0 起，TOML 内的描述均使用中文；同时在 `zh_cn.json` / `en_us.json` 中提供了 `nightmare_core.config.*` 翻译键，供配置界面类模组读取。

如果是从旧版本升级，Forge 不一定会重写已有 TOML 的注释。想看到完整中文描述，请先备份并删除旧的 `config/nightmare_core-common.toml`，让服务器重新生成；这会恢复默认值。

修改配置后重启服务器/客户端。概率和数量会在每次判定时读取。

## 数据包定制

### 黑名单标签

- 方块：`data/<你的命名空间>/tags/blocks/no_fragment_drops.json`，标签 ID 为 `nightmare_core:no_fragment_drops`。
- 实体：`data/<你的命名空间>/tags/entity_types/no_fragment_drops.json`，标签 ID 为 `nightmare_core:no_fragment_drops`。

示例：

```json
{
  "replace": false,
  "values": [
    "minecraft:spawner",
    "minecraft:reinforced_deepslate"
  ]
}
```

实体标签默认包含 `minecraft:armor_stand`。

### Curios 槽位标签

- 梦魇槽位物品标签：`curios:nightmare`。
- 赐福槽位物品标签：`curios:blessing`。
- 护符槽物品标签：`curios:charm`（Curios 标准槽位；本模组只把终焉之果加入该标签）。

如果要让整合包自制的饰品也能放入赐福槽，把物品加入 `curios:blessing` 标签即可。注意：该物品不会自动获得本模组的赐福数值审计保护。

### 玩家槽位绑定

槽位类型本身不会自动出现在玩家身上。本模组通过 `data/nightmare_core/curios/entities/player.json` 把 `nightmare`、`blessing` 和标准 `charm` 绑定到 `minecraft:player`；如果数据包使用 `replace: true` 覆盖玩家实体槽位，需要手动保留这三个槽位。

### 配方覆盖

直接在自己的数据包中使用相同路径覆盖 `data/nightmare_core/recipes/*.json`。如果不想让玩家通过配方书看到，可以同时删除对应的 `data/nightmare_core/advancements/recipes/*.json`。

`nightmare_core:forging` 配方可设置 `forge_time`（整数，游戏刻；省略则为 100，允许 1–72000）。每个材料条目默认数量为 1；需要多个物品时可写成 KubeJS 输入项包装对象（`count` + `ingredient`）。下面的示例以内置血月护腕配方为基础，仅把铁锭数量改为 3，用于演示格式而非内置数值：

```json
{
  "type": "nightmare_core:forging",
  "ingredients": [
    { "item": "nightmare_core:tidal_tear" },
    { "item": "minecraft:redstone_block" },
    { "count": 3, "ingredient": { "item": "minecraft:iron_ingot" } },
    { "item": "minecraft:leather" }
  ],
  "fragment_cost": 16,
  "forge_time": 100,
  "result": { "item": "nightmare_core:bloodmoon_bracer" }
}
```

同一组输入对应多个产物时，为每个产物各定义一个 `nightmare_core:forging` 配方即可，无需额外字段。祭坛按配方 ID 的字典序排列候选，左右箭头按该顺序循环；内置 22 个配方输入互不相同，因此只有数据包或 KubeJS 添加了同输入配方时才会出现选择步骤。

## 从源码构建

```powershell
# 改成你本机的 JDK 17 路径
$env:JAVA_HOME = 'D:\java\java17'
.\gradlew.bat build
```

产物：`build/libs/nightmare_core-1.20.1-1.1.0.jar`。

仓库中的 `dist/` 已放置构建完成的 jar 和 `SHA256SUMS.txt`，可以直接分发：

```
b928622c8b4fd05c1cc33ea49d85353f525d92418f476d98e3b32c8424632326  nightmare_core-1.20.1-1.1.0.jar
```

`libs/curios-forge-5.14.1+1.20.1.jar`、`libs/geckolib-forge-1.20.1-4.8.3.jar`、`libs/jei-1.20.1-forge-15.20.0.130.jar`、`libs/kubejs-forge-2001.6.5-build.16.jar` 和 `libs/rhino-forge-2001.2.3-build.10.jar` 仅作为本地编译/测试依赖，不会被放进模组 jar，也不会随模组分发。Curios、GeckoLib 为硬前置；JEI 与 KubeJS 为可选前置。

## 验证记录

- 在 **Forge 47.4.16** 专用服务器 + **Curios 5.14.1** + **GeckoLib 4.8.3** + **JEI 15.20.0** + **KubeJS 2001.6.5** 上完成生产环境加载测试。
- **1.1.0 多候选产物选择**：隔离 Forge 47.4.16 专用服务器（Curios 5.14.1、GeckoLib 4.8.3）上 **80 项断言全部通过**。测试数据包追加 4 个祭坛配方：3 个相同输入（铁锭＋金锭）的候选分别产出苹果、胡萝卜、面包，消耗为 4/7/2、时长为 5/9/3 tick；另有 1 个钻石→绿宝石的单候选。服务器实际加载 **1210 个总配方、26 个 forging 配方**（22 个内置 ＋ 4 个测试），内置 `bloodmoon_bracer` 等锻造配方仍可用。覆盖：候选 ID 排序；多候选未选择时连续 20 tick 不推进、不扣燃料、不动材料；选择后才推进；按所选产物扣除正确成本并产出正确结果；前后循环、环绕、切换重置进度；连续两次锻造沿用同一选择；单候选自动推进和自动锻造；修改输入立即重置进度；输入失效清空选择；燃料不足与输出阻塞时保留选择；NBT 保存/读取及旧 `ActiveRecipe` 回退；服务端菜单按钮选择、非法 ID 与距离校验。正式 jar 已移除自测类并完成 `clean build`，并在 Forge 47.4.16 + JEI 15.20.0 专用服务器上通过启动/关闭冒烟测试；客户端产物预览/箭头 GUI 已编译，但**尚未在真实游戏客户端中截图验收**。
- **1.0.4 JEI 数量角标**：使用工程内 **JEI 15.20.0.130** API 编译通过，输入槽在数量大于 1 时调用 `IRecipeSlotBuilder.setOverlay(...)`，并在 `IngredientCountOverlay.draw` 中以 `(槽位 x + 17 - 文字宽度, 槽位 y + 9)` 绘制白色带阴影数字，与 `GuiGraphics#renderItemDecorations` 的原版物品堆叠数量位置和样式一致；数量为 1 时不注册覆盖层。已核对当前整合包安装的 **JEI 15.59.0.210** 字节码：`setOverlay` 方法仍存在，且 `RecipeSlot.draw` 先渲染物品、再渲染该覆盖层，因此数字绘制在输入物品之上。输入材料槽的数量悬停回调已删除，`jei.nightmare_core.ingredient_count` 的中英文条目同步移除；保留燃料和产出槽的原有悬停信息。正式 jar 已移除自测类并完成 `clean build`，并在 Forge 47.4.16 + JEI 15.20.0 专用服务器上完成启动/关闭冒烟测试；视觉部分为编译、API 与渲染顺序核对，**尚未启动真实客户端截图验收**。
- **1.0.3 终焉之果**：隔离 Forge 47.4.16 专用服务器（Curios 5.14.1、GeckoLib 4.8.3；仅安装本模组与硬前置）上 **97 项断言全部通过**：物品与菜单均注册为 `nightmare_core:final_fruit`，运行时配方查询确认无合成配方；`CurseType` 仍为七项，`allMask=127`，新物品默认全部压制；`ItemStack` 存档/读档保留 NBT 整型 `SuppressedCurses`，0xFF 高位被裁掉，清零可往返，字符串等非法类型回退为全部压制。玩家槽位实测为 `[charm, nightmare, blessing]`，终焉之果物品标签为 `[charm, blessing]`；`canEquip` 与 Curios `isStackValid` 接受护符/赐福槽，拒绝梦魇槽、装饰槽和无实体上下文；右键自动装备已关闭。实际诅咒判定中，裸梦核使七项全部 `active`，默认终焉之果使七项全部失效，部分掩码只关闭所选两项；赐福槽单件、护符＋赐福双件并集、强行塞入梦魇槽不生效、仅手持不生效均已验证。菜单侧：逐项切换、全部压制、全部解除、0→单项→全部、连续七次点击关闭全部七项、无效按钮/外部玩家/手持物品被替换均按预期拒绝或生效，主手与副手菜单互不串改，关闭钩子无异常。正式 jar 已移除自测源码并完成 `clean build`；终焉之果 GUI 已通过编译和槽位/按钮/同步逻辑的服务端测试，但**未在真实游戏客户端中进行实机截图验收**，实际布局、字体宽度与 Shift + 右键打开流程仍属于客户端待验收项。
- **1.0.2 单格材料数量**：隔离 Forge 47.4.16 专用服务器（Curios 5.14.1、GeckoLib 4.8.3、KubeJS 2001.6.5-build.16、Rhino 2001.2.3-build.10、Architectury 9.2.14）上 **32 项断言全部通过**：22 个内置配方加载且全部材料数量仍为 1；KubeJS `'3x minecraft:iron_ingot'`、`Item.of('minecraft:copper_ingot', 4)`、同物品不同数量与无数量写法均加载并保留/默认正确数量；KubeJS 内置 `InputItem[]` 会丢弃数量，因此新增自定义带数量输入数组组件。JSON 的 KubeJS 包装格式、直接 `count` 字段、缺省/越界钳制与网络往返均通过；祭坛以铁 5 + 金 2 的堆叠匹配铁 3 + 金 2 配方，第 5 刻只扣除 3 铁和 2 金，剩余 2 铁，燃料减少 1 点；输入只有 2 铁时配方不匹配且连续 tick 不产出、不扣料；同物品两个槽位按 2/1 倒序仍可回溯匹配并全额消耗；用 `Item.of` 数量配方合成后正确保留多余材料；无数量配方仍按 1 个合成。正式 jar 已移除自测类并完成 `clean build`；JEI 编译通过，但 JEI 材料数量提示与祭坛 GUI 未在真实客户端截图验收。
- **1.0.1 锻造时长**：在隔离 Forge 47.4.16 专用服务器（Curios 5.14.1、GeckoLib 4.8.3、KubeJS 2001.6.5-build.16、Rhino 2001.2.3-build.10、Architectury 9.2.14）上 **42 项断言全部通过**：22 个内置配方全部加载且 `forge_time=100`；旧三参数 KubeJS 调用加载为默认 100 刻、四参数调用设置 5/7 刻；JSON `forge_time` 缺省/显式/越界、构造器钳制及网络序列化往返均正确；祭坛在 5 刻配方下第 1–4 刻无产物、第 5 刻消耗材料与 1 点燃料并产出；默认 100 刻配方第 99 刻无产物、第 100 刻产出；切换配方时进度从 3/5 重置为 1/7；缺少材料会重置并从 1 重新开始；NBT 保存 `Progress`/`ForgeTime`/`ActiveRecipe`，读档后从 2/5 继续并在第 3 个恢复后的 tick 完成。KubeJS 测试添加 5 条配方、0 失败。正式 jar 已移除自测类并完成 `clean build`；JEI 编译通过，但 JEI 与祭坛 GUI 的时长显示尚未在真实客户端截图验收。
- Curios 输出 `Loaded 12 curio slots`，`/curios list` 确认槽位类型存在：
  - `nightmare - nightmare_core`
  - `blessing - nightmare_core`
- **玩家实体实际槽位**：`CuriosApi.getPlayerSlots(overworld)` 输出 `[nightmare, blessing]`，确认不是只有全局槽位类型，而是玩家真的拥有这两个槽位。
- **七重诅咒测试**：生命上限在 0 级为 `2.0`（10%×20），180 级为 `18.0`（90%×20）；装备佑命后不被压回（`20.0`）。
- **伤害规则测试**：4 点攻击被取消（`lowCanceled=true`）；10 点攻击变为 8；清醒时 5 点受伤变为 10；装备醒识后保持 5。
- **精神失常测试**：把最后入睡时间回拨后获得效果；装备晓理后效果被清除；入睡后效果被清除。
- **梦魇实体测试**：默认配置下生命 `20`、简单难度伤害 `3`、移动速度属性 `0.23`、护甲 `2`，与僵尸一致。
- **梦魇专属材料测试**：五种实体分别映射到颅骨片、无名血、瞳齿、灰影、断指。
- **属性/功能赐福测试**：余烬王冠提供 +2 护甲、+0.5 护甲韧性，并正确施加抗火；不压制任何诅咒。
- **阳光测试**：白天暴露在天空下时，20 生命的梦魇按每秒 6 点扣血：20 → 14 → 8 → 2 → 死亡；可通过配置调整。
- **刷怪蛋**：五种梦魇刷怪蛋已注册并通过服务端加载；物品模型使用原版 `template_spawn_egg`。
- **模型动画**：梦魇之眸已改用 GeckoLib `riven_eyeball` 模型，动画名为 `glare` / `bite` / `move`。
- **弹射物测试**：服务端成功召唤 `nightmare_core:nightmare_projectile`，位置与实体注册正常；无重力与慢速逻辑已接入。
- **弹射物配置**：服务端生成 `eyeProjectileDamage=3.0` 与 `eyeProjectileSpeed=0.22`，代码读取正常。
- **音效**：五段 MP3 已转成单声道 OGG Vorbis，`sounds.json` 注册五个音效事件。
- **名称渲染**：新生成梦魇无 `CustomName`，且 `shouldShowName()` 返回 false。
- **村民行为**：梦魇与村民近距离共处 8 秒后村民仍为 20 生命；`setTarget` 会拒绝村民/流浪商人。
- **飞行测试**：在 `y=-59` 召唤梦魇之眸，无目标时稳定在 `y≈-59`（地面约 `y=-60`，约 1 格高度）；锁定目标后可在 0.5–2 格范围内升降。
- **碰撞箱**：`getDimensions` 对梦魇之眸返回 `0.8×0.8` 底面、`0.8` 高度；直接创建和自然生成的实测尺寸均为 `0.8×0.8`。
- **模型重置**：新的 `riven_eyeball.geo.json` 含 26 根骨骼、1624 个立方体；动画键已统一为 `glare` / `bite` / `move`。
- **撕咬时序**：动画/音效在攻击开始时触发，伤害在 10 tick 后结算。
- **撕咬修复**：动画键与控制器触发名一致，均为短名；避免完整 `animation.riven_eyeball.*` 不匹配导致动画不播放。
- **自然生成测试**：未佩戴梦核时 `beforeCore=false`；佩戴后 `hasCore=true`，100% 判定下成功生成 6 只并达到附近上限。
- **月相权重**：满月测试 `phaseFavored=0`，对应梦魇之眸。
- **旧实体修复**：旧存档中的梦魇之眸会在 tick 检测到非 0.8 尺寸时自动 `refreshDimensions()`。
- **掉落修复测试**：用刷怪蛋/召唤生成的梦魇被击杀后掉落 2 个梦魇碎片 + 2 个专属材料，掉落事件正常。
- **梦核依赖测试**：赐福 `canEquip` 不再检查梦核；未佩戴梦核时由 tick 检查将赐福退回背包，佩戴后正常保留。
- **变体测试**：梦魇之颅 32 生命/2.1 伤害；梦魇之影移速 0.345；梦魇之心移速 0；无附魔铁剑对梦魇之影 10 点伤害降至 6；梦魇之心光环取消周围梦魇伤害。
- **首次睡觉测试**：首次触发掉落 1 枚梦核（`first=1`），第二次不再掉落（`second=1`），持久化标记为 `true`。
- **配方检查**：当前共 **32 个配方**：22 个梦魇祭坛锻造配方、3 个工具配方、1 个梦魇祭坛方块配方、1 个梦魇质配方、5 个一级赐福回收配方。
- **梦魇质燃料测试**：2 个梦魇质（20 点）锻造 16 点配方，产物正常生成，燃料槽清空并储存剩余 4 点。
- **逐级晋升**：二级配方消耗对应一级饰品，三级配方消耗对应二级饰品；示例：血月护腕 → 余烬王冠 → 深渊王冠。
- **压制赐福三级**：七件压制赐福均已改为三级，并通过对应二级饰品晋升。
- **KubeJS 联动**：服务端加载 KubeJS 插件，测试脚本通过 `event.recipes.nightmare_core.forging(...)` 成功添加 1 条配方，0 失败。
- **赐福瓶测试**：使用后只从一级饰品池抽取 1 件。
- **JEI**：编译期接入 JEI 15.20.0；客户端注册梦魇祭坛锻造分类与催化剂。
- **群体生成测试**：诅咒 1 单次触发实测生成 6 只不同梦魇；自然生成与睡眠遭遇共用 `NightmareGroupSpawner`。
- **keepInventory 修复**：所有赐福饰品的 Curios `getDropRule` 在 `keepInventory=true` 时返回 `ALWAYS_KEEP`，不会在死亡时掉落；关闭该规则时保持原版掉落行为。
- **重生恢复**：死亡时记录梦核与赐福槽位快照；重生后先补装梦核并恢复 3 个赐福槽，再按快照把赐福重新放回槽位。服务端模拟测试结果为 `core=true heart=true crown=true slots=3 inv=0`，即梦核与两件赐福均重新装备且背包无残留。
- **登录恢复**：退出时把梦核/赐福槽快照写入玩家持久数据；重进后恢复 3 个赐福槽并按快照重新装备。服务端模拟测试结果为 `core=true heart=true crown=true slots=3 inv=0`。
- **死亡恢复（持久槽位）**：死亡/重生模拟事件链路后连续调用 5 次 Curios `processSlots`，结果仍为 `core=true heart=true crown=true slots=3 inv=0`；槽位修饰使用 permanent，不会被后续槽位刷新清除。
- **固定槽位测试**：`writeTag` → `readTag` 后梦核仍在、赐福槽为 3，且两件赐福仍装备、背包无残留。
- **旧槽位迁移测试**：先人为添加一个旧 +3 修饰，`ensure` 前为 3 槽，清理并重加后仍为 3 槽，连续两次调用仍为 3，不会叠成 6。
- **完整重进测试**：`onLogout → writeTag → readTag → onLogin → tick` 后为 `core=true heart=true crown=true slots=3 inv=0`。
- **完整死亡测试**：`onDeath → readTag → onClone → tick` 后为 `core=true heart=true crown=true slots=3 inv=0`。
- **固定槽位测试**：`writeTag → readTag` 后为 `core=true heart=true crown=true slots=3 inv=0`，赐福不再被判为无效。
- **0.8.24 真实重生测试**：在 Forge 47.4.16 + Curios 5.14.1 专用服务器上使用真实 `PlayerList.respawn`（先移除旧玩家、能力失效，再触发 `PlayerEvent.Clone`），并模拟 Curios 把赐福判为无效后放入背包；0.8.24 在重生后第 2 tick 按死亡快照重新装备，结果为 `core=true equipped=[ember_heart@0, dusk_charm@1] invTrinkets=[]`。
- **0.8.24 对照复现**：同一真实重生测试中，0.8.22 在 40 tick 后仍为 `core=true equipped=[] invTrinkets=[ember_heart@0, dusk_charm@1]`，即赐福留在背包、未回槽；0.8.24 依靠死亡事件快照在第 2 tick 恢复。
- **0.8.24 掉落行为**：`keepInventory=false` 时掷出 2 个赐福掉落物（`dropEntities=2`），重生后赐福槽保持为空，不会被快照恢复，符合原掉落规则。
- **0.8.24 旧槽位迁移**：带旧 +3 永久修饰的 6 个赐福槽在重生恢复时收缩为 3 槽，两件赐福仍装备且背包无残留。
- **0.8.24-fix 卸载梦核**：手动移除梦核后立即收起赐福槽，结果为 `core=false slots=0 equipped=[] inv=[ember_heart, dusk_charm]`；重新装备梦核并恢复后为 `core=true slots=3 equipped=[ember_heart@0, dusk_charm@1] inv=[]`。
- **0.8.24-fix 重生回归**：真实 `PlayerList.respawn` + keepInventory 后仍为 `core=true slots=3 equipped=[ember_heart@0, dusk_charm@1]`，收起逻辑不会破坏死亡恢复。
- **0.8.24-fix 重进检查**：`writeTag → readTag` 后无梦核时由登录恢复收起为 0 槽（临时收起修饰不入存档）；重新装备梦核后恢复 3 槽。
- **0.8.24-fix 旧修饰清理**：旧 +3 永久修饰在无梦核时收起为 0 槽，有梦核时清理后保持 3 槽。
- **0.8.24-fix 模型下移**：梦魇之眸 GeckoLib 渲染在 `preRender` 中沿 Y 轴平移 `-0.3` 格，编译与服务端加载通过。
- **0.8.25 梦魇之颅模型**：`nightmare_skull.geo.json` 解析为 51 根骨骼 / 294 个立方体，贴图 128×128 与几何描述一致；动画文件包含 `idle`（2.4 秒）/ `walk`（0.8 秒）/ `attack`（1.0 秒）且引用的骨骼全部存在；`ClientEvents` 将 `ashen_nightmare` 注册到 `NightmareSkullGeoRenderer`，服务端加载 `Done`、无资源报错。
- **1.0.0 美术与本地化**：逐字节核对提供资源：32 张物品图标 + 2 张槽位图标（共 34 张 PNG，均 16×16 RGBA）以及 `models/item/ember_blade.json`（`parent: minecraft:item/handheld`，`layer0: nightmare_core:item/ember_blade`）全部替换并与源文件一致。语言审计：七件赐福中文名更新为 **安眠 / 佑命 / 砺锋 / 定知 / 醒识 / 明视 / 晓理**（分别绑定原 ID `vigil_carapace / ember_heart / dreamrend_fang / stonebound_pendant / fleet_feather / dreamhunter_eye / echo_bell`），**祝福袋 → 赐福瓶**；英文同步为 Repose / Life Ward / Keen Edge / Steadfast Mind / Lucid Waking / Clear Sight / Clear Reason / Blessing Bottle；旧中文名在语言文件中无残留。7 段赐福与明视的风味描述、赐福瓶使用/开出提示、配置标签和 `Config.java` 注释均已同步。发布 jar 内 35 个提供文件与源逐字节一致，`META-INF/mods.toml` 版本为 `1.0.0`，无测试类；`gradlew clean build` 成功。未在游戏客户端内截图验收新图标观感。
- 1.0.0 打包上述内容。
- **0.8.38 材料物品名**：`zh_cn.json` 中 `item.nightmare_core.ashen_cinder / tidal_tear / rift_shard / vigil_eye / hollow_shell` 分别改为 **颅骨片 / 无名血 / 瞳齿 / 灰影 / 断指**；`en_us.json` 对应改为 **Skull Shard / Nameless Blood / Eye Tooth / Gray Shadow / Severed Finger**。审计整个资源目录：旧名（灰烬余烬、潮汐之泪、裂隙碎片、守夜之眼、空壳残片）在语言文件中已无残留；物品注册 ID、配方、掉落、贴图均未改动。发布 jar 中语言文件与源码逐字节一致。
- 0.8.38 打包上述内容。
- **0.8.37 祭坛破坏掉落**：Forge 47.4.16 服务端实测 `dropContents`：`640 → 64 梦魇质 + 0 碎片`；`635 → 63 梦魇质 + 5 碎片`；`16 → 1 梦魇质 + 6 碎片`；`100 → 10 梦魇质 + 0 碎片`；`9 → 0 梦魇质 + 9 碎片`；`0 → 无掉落`。满储量 640 且燃料槽留有 7 个待转化碎片 → `64 梦魇质 + 7 碎片`，无丢失/重复。真实调用 `level.destroyBlock(pos, false)`（635 点）同样掉出 `63 梦魇质 + 5 碎片`，`StoredFuel` 清零、燃料槽清空、方块已移除。
- **0.8.36 碰撞箱与眼高**：服务端（Forge 47.4.16）逐一创建并生成五种梦魇实测：`ashen_nightmare`、`tidal_nightmare` 的 BB / EntityType / `getDimensions` 均为 **0.6×1.0**（旧 1.95 高），眼高分别为 **0.65 / 0.5**；`rift_nightmare` 为 **1.0×1.0**（旧 0.8，深度同为 1.0），眼高 **0.5**（旧为僵尸硬编码 1.74）；`vigil_nightmare` 与 `hollow_nightmare` 保持 0.6×1.95、眼高 1.74。全部成功生成。梦魇之眸模型 Y 偏移改为 −0.25（原 −0.3）。
- 0.8.36 打包上述内容。
- **0.8.35 祭坛模型转换**：`design/source/nightmare_altar.bbmodel`（Blockbench free 格式，37 立方体、15 组、4 个 Y 轴旋转组）经 `tools/convert_altar_model.py` 转换为 37 元素 / 222 面的 Java 方块模型。独立运行原版 `BlockModel.fromStream` 解析通过：`elements=37 rotations=12 material0=nightmare_core:block/nightmare_forge particle=nightmare_core:block/nightmare_forge`；旋转全部为 0/±22.5/±45 单轴（8 个火漆印 45°、4 个 claw_tip 22.5°）。组旋转（Y 90/180/270）已烘焙到坐标/面方向；`hooked_fang` 的 9° 双轴与 `claw_tip` 的 30°/28° 双轴因原版限制分别近似为 0° 与 22.5° 单轴，最大顶点偏差约 0.62 格。几何范围 0–16 × 0–15.89 × 0–16。贴图 64×64 RGBA（3329 不透明 / 767 全透明像素），客户端注册 `RenderType.cutout()`。
- **0.8.35 翻译与加载**：Forge 47.4.16 服务端实测放置成功、BlockEntity 存在，注册名保持 `nightmare_core:nightmare_forge`；英文解析为 `Nightmare Altar` / `Nightmare Altar Forging`；`zh_cn.json` 中 block/container 均为「梦魇祭坛」、JEI 分类为「梦魇祭坛锻造」，旧名「梦魇工坊」无残留。未在游戏客户端内截图验收渲染观感。
- 0.8.35 打包上述内容；服务端正常加载，无数据包解析错误。
- **0.8.34 梦魇值燃料机制**：服务端实测（Forge 47.4.16）：往燃料槽 `setItem` 64 个梦魇碎片 → `stored=64`、`data[2]=64`、槽位立即清空；`stored=635` 时放入 10 个 → 只转化 5 个至 640、槽内剩 5；满储量再放 3 个仍留在槽内。NBT 保存 `StoredFuel=640` 重载后保持 640、槽内 3 个仍待转化；写入 9999 读回被夹到 640。满储量时经 `InvWrapper.insertItem` 插入 4 个 → 剩余数 0、槽内 3→7 不丢物。设置 20 点并放入 `bloodmoon_bracer`（cost 16）原料后 `tick()` 100 次：先吸收槽内 7 个 → 27，完工扣 16 → **11**，产出 1 个血月护腕、输入槽清空、燃料槽清空；再放 2 个梦魇质 → **31**（+20）。
- **0.8.34 GUI 贴图与布局**：主贴图 256×256、JEI 贴图 110×78 与提供的源文件 SHA-256 完全一致；JEI 继续用 `setTextureSize(110,78)` 1:1 采样，燃料提示单行绘制于新底部文本框（interior 3,57–106,67）。主界面燃料罐框 (10,18,13,33)、渐变填充精灵 (179,35,11,31) 映射到内区 (11,19,11,31)；进度箭头精灵 (176,0,22,16) 与背景暗箭头对齐；Menu 输入槽 (30+18c,17+18r)、产物槽 (116,35)、燃料槽 (8,53) 均与新贴图框线吻合。预览见 `design/nightmare_forge_gui_preview.png`、`design/jei_forge_fixed_preview.png`（布局示意，未在游戏客户端内截图）。
- 0.8.34 打包上述内容。
- **0.8.33 JEI 背景 UV 修复**：对照玩家 0.8.32 截图确认背景仍被拉伸；检查 JEI `DrawableBuilder` 默认 `textureWidth/textureHeight = 256×256`，`createDrawable(TEXTURE, 0, 0, 110, 78)` 会把图片左上角 `110/256 × 78/256` 区域拉伸铺满 110×78。改用 `helper.drawableBuilder(TEXTURE, 0, 0, 110, 78).setTextureSize(110, 78).build()` 后 UV 与像素 1:1；校验背景槽位框线坐标与 `setRecipe` 的输入槽 `(1+18c, 1+18r)`、燃料槽 `(58,36)`、产物槽 `(84,18)` 一一对齐。`javap` 确认编译后的构造器调用 `setTextureSize(110,78)`。仍为客户端视觉项，未在游戏客户端内截图。
- **0.8.32 JEI 祭坛页布局**：改为 110×78 背景（原 110×54），燃料提示改为在槽位下方从 y=57 起按 106 像素宽自动换行、居中绘制（`Font.split` + `GuiGraphics.drawCenteredString`）。槽位最下缘 y=52，文字起点 y=57，无重叠；中文一行、英文两行均落在背景内（见 `design/jei_forge_fixed_preview.png` 布局示意图）。JEI 为客户端类，本项通过编译、资源尺寸/引用检查与布局示意验证，未在游戏客户端内打开 JEI 截图。
- **0.8.31 缺失物品纹理**：审计 `ModItems` 全部 39 个注册物品，补齐 `dusk_charm`（暮色护符）、`dream_sand_pouch`（梦沙袋）、`thorn_bracer`（荆棘护腕）的 16×16 RGBA 图标与 `models/item/*.json`；审计结果：缺失模型 0、缺失贴图 0（刷怪蛋使用原版 `template_spawn_egg` 无需独立贴图），40 个物品模型 JSON 全部解析通过且引用的纹理均存在。三件物品的生成函数已加入 `tools/generate_assets.py`。
- 0.8.31 打包上述内容。
- **0.8.30 梦魇之手模型**：`nightmare_hand.geo.json` 为 20 根骨骼 / 67 个立方体，贴图 128×128；动画 `idle` 3.2 秒、`walk` 1.04 秒、`attack` 1.6 秒、`hurt` 0.56 秒，引用的骨骼全部存在；`ClientEvents` 将 `hollow_nightmare` 注册到 `NightmareHandGeoRenderer`，并移除原版僵尸占位渲染器。
- **0.8.30 梦魇之手音效**：服务端实测待机=`minecraft:entity.spider.ambient`、受击=`minecraft:entity.spider.hurt`、死亡=`minecraft:entity.spider.death`，音量 1.0；脚步使用 `SPIDER_STEP`（0.15 音量，与蜘蛛一致）；实体创建/生成/受击成功（`interval=20 normalDamage=3.0 maxHealth=20.0 speed=0.23`）。
- 0.8.30 打包上述内容；服务器正常加载，无数据包解析错误。
- **0.8.29 梦魇之影放大**：`NightmareShadowGeoRenderer.MODEL_SCALE` 由 `0.55F` 改为 `0.825F`（0.55 × 1.5）；模型高度约 1.95 → 2.92 格、宽度约 0.80 → 1.20 格，仅客户端渲染缩放变化，碰撞箱与数值不变。
- **0.8.28 梦魇之影模型**：`nightmare_shadow.geo.json` 为 21 根骨骼 / 106 个立方体，贴图 64×64；动画 `idle` 3.6 秒、`walk` 1.6 秒、`attack` 1.45 秒、`hurt` 0.74 秒，引用的骨骼全部存在；`ClientEvents` 将 `vigil_nightmare` 注册到 `NightmareShadowGeoRenderer`（0.55 倍缩放）。
- **0.8.28 梦魇之影无声**：服务端实测创建/生成/受击成功（`interval=20 normalDamage=3.0 maxHealth=20.0 speed=0.345`）；反射调用 `getAmbientSound` / `getHurtSound` / `getDeathSound` 均返回 `null`，`getSoundVolume()` 为 `0.0`，`playSound` 两个重载调用不抛异常。
- 0.8.28 打包上述内容；服务器正常加载，无数据包解析错误。
- **0.8.27 梦魇之心模型**：`nightmare_heart.geo.json` 解析为 6 根骨骼 / 40 个立方体，主贴图与自发光贴图均为 512×512；`idle` 动画 4.0 秒循环且引用的骨骼全部存在；`ClientEvents` 将 `tidal_nightmare` 注册到 `NightmareHeartGeoRenderer`，发光层 `NightmareHeartGlowLayer` 使用 `_e` 贴图的 `RenderType.eyes` 叠加。
- **0.8.27 梦魇之心音效与实体**：`nightmare_heart_idle` / `nightmare_heart_hurt` / `nightmare_heart_death` 三个声音事件注册成功；`待机.mp3` 转为 8.046 秒、44.1 kHz 单声道 OGG Vorbis（约 90 kbps）；服务端实测创建并生成 `tidal_nightmare`：`interval=20 normalDamage=3.0 maxHealth=20.0 speed=0.0`，资源均在 classpath 中。
- 0.8.27 打包上述内容；服务器正常加载，无数据包解析错误。
- **0.8.26 重击数值**：服务端实测 `Config.SKULL` 默认 easy/normal/hard = `4.2 / 4.2 / 4.2`、`attackIntervalTicks = 40`，其余变体为 `20`；实际创建 `ashen_nightmare` 得到 `interval=40 normalDamage=4.2 maxHealth=32.0` 并成功生成。`NightmareAttackGoal` 替换原版 `ZombieAttackGoal`，攻击冷却读取各自变体的 `attackIntervalTicks`。
- **0.8.26 梦魇之颅音效**：`nightmare_skull_idle` / `nightmare_skull_attack` / `nightmare_skull_hurt` / `nightmare_skull_death` 四个声音事件注册成功；`待机.mp3`、`攻击.mp3` 已转为 44.1 kHz 单声道 OGG Vorbis（96 kbps，各 3.02 秒）；受击与死亡复用攻击音效文件。
- 0.8.26 打包上述内容；服务器正常加载，无数据包解析错误。
- 0.8.25 打包上述内容；服务器正常加载，无数据包解析错误。
- 0.8.24-fix 打包上述内容；服务器正常加载，无数据包解析错误。
- 0.8.24 打包上述内容；服务器正常加载，无数据包解析错误。
- 0.8.23 打包了上述内容；服务器正常加载，无数据包解析错误。
- **专属配置测试**：服务端生成 `[nightmares.eye/skull/shadow/heart/hand]` 五个独立配置段，以及远程距离、减伤、光环半径、效果时长等机制配置。
- 0.8.17 打包了 **32 个配方** 与 **10 个配方进度**；服务器正常加载，无数据包解析错误。
- 配置文件已实际生成中文 TOML 注释；逐字节检查为合法 UTF-8。
- **同种赐福唯一性测试**：临时假人放入佑命后，再尝试放入第二件同名饰品返回 `duplicateBlocked=true`，放入不同赐福返回 `differentAllowed=true`，且核心展开的赐福槽数量为 3。
- **核心锁定与余烬之刃测试**：生存模式下 `survivalLocked=true`；余烬之刃使用后 `coreAfterBlade=false`、核心回到背包 `coreInInventory=1`、耐久消耗 `bladeDamage=64`。
- **睡眠梦魇测试**：调试强制生成成功，默认生命 `20`、简单难度伤害 `3`、移动速度属性 `0.23`。
- **赐福瓶测试**：使用后获得 1 件随机基础赐福（`bagBlessingCount=1`）。
- **无属性审计**：启动日志为 `Curses-only balance audit passed: 7 curses, 3 blessing suppression slots.`，梦核与赐福均不再注册属性修正。
- 服务器正常进入 `Done`，无模组加载错误或数据包解析错误。

## 开发/运行说明

`gradlew runServer` 使用的是 ForgeGradle 开发环境；Curios 的发布 jar 带有面向生产环境的 Mixin refmap，直接放进开发运行环境可能触发 `MixinInventory` 的字段映射错误。这不是本模组的问题，也不影响生产服务器。

推荐用真实 Forge 服务端验证：把构建出的 jar 和 Curios 放进同一个 `mods/`，启动即可。上面的验证记录就是这样完成的。

## 素材说明

- `梦魇核心.png`：核心物品纹理（保留原始素材）。
- `梦魇残片.png`：碎片物品纹理（保留原始素材）。
- `nightmare.png` / `赐福槽.png`：槽位空槽图标；1.0.0 起使用新提供的槽位图。
- `1.0.0 美术替换`：`textures/item/` 下 32 张物品图标、`textures/slot/` 下 2 张槽位图标已全部替换为新提供的 16×16 RGBA 成品图；`models/item/ember_blade.json` 改为 `minecraft:item/handheld`（仍绑定 `nightmare_core:item/ember_blade`）。
- `赐福瓶`：图标为 1.0.0 新提供的 `textures/item/blessing_bag.png`（文件名沿用内部 ID）。
- `颅骨片 / 无名血 / 瞳齿 / 灰影 / 断指`：五种梦魇专属材料图标（1.0.0 新图）。
- `余烬王冠 / 潮汐吊坠 / 裂隙之瞳 / 守夜提灯 / 空壳护符`：五件基础属性/功能赐福图标。
- `深渊王冠 / 虚空护手 / 命运骰子`：三件强力数值/机制赐福图标。
- `暮色护符 / 梦沙袋 / 荆棘护腕`：0.8.31 补齐的 16×16 图标与物品模型；1.0.0 起图标亦替换为新提供的成品图。
- `终焉之果`：1.0.3 新增的开发者调试饰品图标，使用提供的 16×16 RGBA 成品图；原始文件保留在 `design/source/final_fruit.png`，并纳入 `tools/generate_assets.py` 的素材复制与模型生成列表。
- `梦魇`：五种梦魇（眸、颅、心、影、手）全部使用 GeckoLib 模型与动画。
- `精神失常`：状态效果图标位于 `assets/nightmare_core/textures/mob_effect/insanity.png`。
- `梦魇祭坛界面`：0.8.34 起使用新提供的 `nightmare_forge.png`（256×256 主界面）与 `jei/nightmare_forge.png`（110×78 JEI 背景）；布局预览见 `design/nightmare_forge_gui_preview.png` 与 `design/jei_forge_fixed_preview.png`。
- `梦魇祭坛模型`：0.8.35 由提供的 `梦魇祭坛.bbmodel` 转换；源文件保存在 `design/source/nightmare_altar.bbmodel`，转换脚本为 `tools/convert_altar_model.py`；贴图为 64×64 透明 PNG `textures/block/nightmare_forge.png`。

原始素材在 `design/source/` 中保留；早期物品图标由 `tools/generate_assets.py` 生成，但 1.0.0 起发布包内的物品/槽位图标以新提供的素材为准。重新生成：

```powershell
python tools/generate_assets.py
python tools/generate_data.py
python tools/convert_altar_model.py
```

## 已知边界

- 依赖 Curios 的槽位与饰品判定；没有 Curios 时无法运行。
- 只对真实 `ServerPlayer` 生效；假人、创造模式、旁观模式不参与掉落。
- 方块掉落以 `BlockEvent.BreakEvent` 为准，被保护插件取消的破坏不会掉落。
- 如果服务器安装了改变 `Attributes.LUCK` 的模组，概率会按最终幸运属性计算；这是有意的，不属于抢夺/时运。
- 梦魇祭坛仅在多个配方同时匹配 3×3 输入时显示产物切换箭头；唯一匹配会自动采用并立即开始，不需要额外点击。切换产物会重置当前进度，燃料不足或输出阻塞时不会自动替玩家改变选择。
- 祭坛的产物预览、页码与左右箭头界面已通过编译和菜单/同步逻辑的服务端测试，但尚未在真实游戏客户端中截图验收鼠标交互与最终排布。
- 取核心后赐福不会被 Curios 销毁；tick 检查会把它们退回背包。建议在安全位置使用余烬之刃。
- 同种赐福不可重复；通过命令强行放入的重复项会在最多 1 秒内被服务器退回。
- 生存模式无法通过 Curios 界面取下核心；创造模式保留管理员取下途径。
- 睡眠梦魇使用五种独立自定义实体类型；五种梦魇全部使用 GeckoLib 模型，其他模组对僵尸的强化/削弱不再影响模型表现。
- 梦魇默认属性与原版僵尸一致，并全部可在配置中修改；旧的 200 生命/12-18 伤害/0.8 格每秒不再是默认值。
- 五种梦魇全部使用 GeckoLib 自定义模型与动画；梦魇之影完全无声，梦魇之手使用原版蜘蛛音效。
- 梦魇刷怪蛋支持五种实体，可在创造物品栏或 `/give` 中获取。
- 七重诅咒与三赐福槽的取舍是刻意设计的；赐福瓶只给随机一级饰品，不保证能拿到想压制的诅咒对应件。
- 终焉之果是开发者调试饰品，不属于常规三槽取舍，也没有合成配方；其配置界面需要手持后 Shift + 右键打开，并且没有 GUI 快捷键绑定。
- 终焉之果的选择界面与按钮同步逻辑已通过编译和服务端集成测试，但尚未在真实客户端中实机验收界面布局与鼠标交互。
- 生命回复上限按当前最大生命值计算；梦核不再改变最大生命值，0 级上限为基础 20 的 10%（2 点），佑命是主要解法。
- 五种梦魇的行为、生命/伤害/移速倍率与生成权重均不同；后续可为各自替换模型。
- 梦核与赐福都不再注册属性修正；旧版“80% 属性上限”机制已完全移除。
- 梦核提示中的「（已被压制）」根据本地玩家当前佩戴的赐福实时计算；在 JEI 等没有玩家上下文的界面中只显示诅咒名称。
- 七件压制赐福只负责压制诅咒；十五件属性/功能赐福只提供属性与效果，不压制诅咒。
- 五种梦魇各自掉落对应专属材料，每只必掉 1–2 个；材料只用于对应赐福配方。
