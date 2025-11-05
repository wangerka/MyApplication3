# Android计算器应用

## 项目简介
这是一个功能完整的Android计算器应用，支持简单计算和科学计算两种模式。

## 核心功能

### 1. 简单计算器（竖屏模式）
- ✅ 基础四则运算：加、减、乘、除
- ✅ 百分比计算
- ✅ 正负号切换
- ✅ 小数点输入
- ✅ 清除功能（C）
- ✅ 实时预览计算结果

### 2. 高级科学计算器（横屏模式）
- ✅ 三角函数：sin, cos, tan（角度制）
- ✅ 反三角函数：asin, acos, atan
- ✅ 对数函数：ln（自然对数）, log（常用对数）
- ✅ 指数函数：exp
- ✅ 开方运算：sqrt
- ✅ 数学常数：π, e
- ✅ 括号运算：支持嵌套括号
- ✅ 退格功能（DEL）

### 3. 历史记录功能
- ✅ 自动保存计算历史（最多100条）
- ✅ 历史记录对话框展示
- ✅ 点击历史记录复用结果
- ✅ 清空历史记录
- ✅ 使用SharedPreferences持久化存储

### 4. 用户体验优化
- ✅ 深色主题设计
- ✅ 圆角按钮带水波纹效果
- ✅ 错误提示Toast消息
- ✅ 横竖屏状态保持
- ✅ 应用后台切换状态保存

## 技术实现

### 核心组件

**1. ExpressionEvaluator.java**
- 表达式词法分析（Tokenization）
- 中缀表达式转后缀表达式（Shunting Yard算法）
- 基于栈的后缀表达式求值
- 支持科学函数计算
- 数值格式化和精度控制

**2. MainActivity.java**
- 计算器主界面
- 用户输入处理
- 表达式构建和显示更新
- 历史记录对话框管理
- 状态保存和恢复

**3. HistoryManager.java**
- 历史记录管理器
- 使用SharedPreferences存储
- JSON序列化/反序列化
- 历史记录限制（100条）

**4. CalculationHistory.java**
- 历史记录数据模型
- 包含表达式、结果、时间戳

**5. HistoryAdapter.java**
- ListView适配器
- 历史记录列表展示

### 布局文件

- `activity_main.xml` - 竖屏简单计算器布局
- `activity_main.xml (land)` - 横屏科学计算器布局
- `dialog_history.xml` - 历史记录对话框布局
- `item_history.xml` - 历史记录列表项布局

### 资源文件

- `btn_operator.xml` - 运算符按钮背景（橙色）
- `btn_number.xml` - 数字按钮背景（深灰）
- `btn_function.xml` - 功能按钮背景（灰色）

## 界面设计

### 竖屏布局（简单计算器）
```
┌─────────────────────┐
│  [历史]             │
│                     │
│   表达式显示区      │
│   结果显示区(大)    │
├─────────────────────┤
│  C   +/-   %   ÷   │
│  7    8    9   ×   │
│  4    5    6   -   │
│  1    2    3   +   │
│  0    0    .   =   │
└─────────────────────┘
```

### 横屏布局（科学计算器）
```
┌──────────────────────────────────────────┐
│  显示区      │  科学函数  │  基础按钮    │
│  [历史]      │  sin  cos  │  C  DEL % ÷ │
│  表达式      │  tan   ln  │  7   8  9 × │
│  结果        │  log sqrt  │  4   5  6 - │
│              │   π    e   │  1   2  3 + │
│              │   (    )   │ +/- 0  . =  │
└──────────────────────────────────────────┘
```

## 单元测试

创建了15个单元测试用例，覆盖：
- 基础四则运算
- 复杂表达式计算
- 括号优先级
- 小数计算
- 百分比
- 科学函数（sin, cos, sqrt, ln, log）
- 异常情况（除零、负数开方、无效表达式）

## 构建说明

### 环境要求
- Android Studio
- Java 17或更高版本
- Android SDK 24+

### 构建步骤
```bash
# 清理项目
./gradlew clean

# 构建Debug版本
./gradlew assembleDebug

# 运行单元测试
./gradlew test
```

## 注意事项

1. **Java版本**：项目需要Java 17才能编译（当前环境为Java 11需要升级）
2. **横竖屏切换**：在AndroidManifest.xml中配置了`android:configChanges="orientation|screenSize"`以优化屏幕旋转体验
3. **历史记录**：使用SharedPreferences而非Room数据库，简化依赖配置

## 未来扩展方向

- [ ] 添加程序员模式（进制转换、位运算）
- [ ] 单位转换功能
- [ ] 自定义主题颜色
- [ ] 更多科学函数（双曲函数、组合排列等）
- [ ] 表达式编辑功能（光标移动、插入删除）
- [ ] 计算历史导出功能

## 项目结构
```
app/src/main/
├── java/com/example/myapplication/
│   ├── MainActivity.java              # 主活动
│   ├── ExpressionEvaluator.java       # 表达式计算引擎
│   ├── HistoryManager.java            # 历史记录管理
│   ├── CalculationHistory.java        # 历史记录模型
│   └── HistoryAdapter.java            # 历史记录适配器
├── res/
│   ├── layout/
│   │   ├── activity_main.xml          # 竖屏布局
│   │   ├── dialog_history.xml         # 历史对话框
│   │   └── item_history.xml           # 历史列表项
│   ├── layout-land/
│   │   └── activity_main.xml          # 横屏布局
│   └── drawable/
│       ├── btn_operator.xml           # 运算符按钮
│       ├── btn_number.xml             # 数字按钮
│       └── btn_function.xml           # 功能按钮
└── AndroidManifest.xml                # 应用配置
```

## 作者
AI辅助开发

## 许可证
MIT License
