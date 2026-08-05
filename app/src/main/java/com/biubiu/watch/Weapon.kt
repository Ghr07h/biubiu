package com.biubiu.watch

/**
 * 振动配置 — 模拟开枪手感的两个触觉阶段
 *
 * @param impact       开枪瞬间的冲击力度，0.0(轻) ~ 1.0(重)
 * @param click        击针/机械的次级振动，0.0(轻) ~ 1.0(重)
 * @param clickDelayMs 冲击和次级振动之间的间隔(毫秒)
 */
data class VibrationConfig(
    val impact: Float = 1.0f,
    val click: Float = 0.6f,
    val clickDelayMs: Int = 50,
)

/**
 * 武器定义
 *
 * 添加新武器只需：
 *   1. 在 WEAPONS 列表末尾加一个 Weapon(...)
 *   2. 把音效文件放到 res/raw/ 目录
 *
 * @param name       显示名称
 * @param emoji      图标 emoji
 * @param soundResId 音效资源，对应 res/raw/ 下的文件（如 R.raw.pistol_shot 对应 res/raw/pistol_shot.mp3）
 * @param cooldownMs 连续两次开火的最短间隔(毫秒)，值越小射速越快
 * @param vibration  振动配置，不填则用默认值(标准手枪手感)
 * @param flashColor 开火闪光颜色，格式 0xAARRGGBB（如 0xFFFF6B35 = 橙色）
 */
data class Weapon(
    val name: String,
    val emoji: String,
    val soundResId: Int,
    val cooldownMs: Long = 600L,
    val vibration: VibrationConfig = VibrationConfig(),
    val flashColor: Long = 0xFFFF6B35,
)

/**
 * 所有武器列表 — 在此处添加新武器
 *
 * cooldownMs 参考值：
 *   手枪     ~600ms    机枪     ~250ms
 *   左轮     ~700ms    霰弹枪   ~900ms
 *   步枪     ~500ms    狙击枪  ~1200ms
 */
val WEAPONS: List<Weapon> = listOf(

    // —— 手枪 ——
    Weapon(
        name       = "手枪",
        emoji      = "🔫",
        soundResId = R.raw.pistol_shot,
        // cooldownMs、vibration、flashColor 都有默认值，可以省略
    ),

    // —— 左轮 —— 更重的冲击，更慢的射速
    Weapon(
        name       = "左轮",
        emoji      = "🤠",
        soundResId = R.raw.revolver_shot,
        cooldownMs = 700L,
        vibration  = VibrationConfig(impact = 1.0f, click = 0.8f, clickDelayMs = 30),
        flashColor = 0xFFFFFFFF,
    ),

    // —— 步枪 —— 干脆利落
    Weapon(
        name       = "步枪",
        emoji      = "🎯",
        soundResId = R.raw.rifle_shot,
        cooldownMs = 500L,
        vibration  = VibrationConfig(impact = 0.8f, click = 0.5f, clickDelayMs = 20),
        flashColor = 0xFFFFCC00,
    ),

    // —— 机枪 —— 快速连射，轻振动
    Weapon(
        name       = "机枪",
        emoji      = "💥",
        soundResId = R.raw.machinegun_shot,
        cooldownMs = 180L,
        vibration  = VibrationConfig(impact = 0.4f, click = 0.3f, clickDelayMs = 0),
        flashColor = 0xFFEE4444,
    ),

    // —— 皮鞭 —— 清脆甩鞭，快速连续
    Weapon(
        name       = "皮鞭",
        emoji      = "🪢",
        soundResId = R.raw.whip_crack,
        cooldownMs = 400L,
        vibration  = VibrationConfig(impact = 0.7f, click = 0.9f, clickDelayMs = 0),
        flashColor = 0xFF8B4513,  // 棕色
    ),

    // —— 哈基米拳法 —— 
    Weapon(
        name       = "哈基米拳法",
        emoji      = "🐱",
        soundResId = R.raw.honey_fist,
        cooldownMs = 700L,
        vibration  = VibrationConfig(impact = 1.0f, click = 0.8f, clickDelayMs = 30),
        flashColor = 0xFFFFFFFF,
    ),

    // —— 曼波拳法 —— 
    Weapon(
        name       = "曼波拳法",
        emoji      = "🌊",
        soundResId = R.raw.waves_fist,
        cooldownMs = 700L,
        vibration  = VibrationConfig(impact = 1.0f, click = 0.8f, clickDelayMs = 30),
        flashColor = 0xFFFFFFFF,
    ),

    // —— 南北绿豆拳法 —— 
    Weapon(
        name       = "南北绿豆拳法",
        emoji      = "🫘",
        soundResId = R.raw.bean_fist,
        cooldownMs = 700L,
        vibration  = VibrationConfig(impact = 1.0f, click = 0.8f, clickDelayMs = 30),
        flashColor = 0xFFFFFFFF,
    ),

    // —— 阿米诺斯拳法 —— 
    Weapon(
        name       = "阿米诺斯拳法",
        emoji      = "🌳",
        soundResId = R.raw.aminuosi_fist,
        cooldownMs = 700L,
        vibration  = VibrationConfig(impact = 1.0f, click = 0.8f, clickDelayMs = 30),
        flashColor = 0xFFFFFFFF,
    ),
)