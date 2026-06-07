# 对话记录：限时折扣与套装购买功能实现

## 用户需求

请在现有 Skin、UserSkin、StoreServiceImpl 基础上扩展两个能力：限时折扣（支持时间窗、折扣率、限购数量）和套装购买（多个皮肤打包价、原子性发放）。需要数据库新增表与字段、价格计算服务抽象、并发安全的库存扣减、以及与后台管理 AdminController 的配置入口对接，并保证旧购买接口不变。

## 实现方案

### 一、数据库设计

**新增表：**

1. **skin_discount**（限时折扣表）
   - 支持时间窗（start_time, end_time）
   - 折扣率（discount_rate 0-1）
   - 限购数量（limit_per_user）
   - 独立库存（stock）
   - 状态控制（status 1启用/0禁用）

2. **skin_bundle**（皮肤套装表）
   - 套装名称、图片、描述
   - 套装打包价 + 自动计算原价
   - 支持时间窗限制
   - 独立库存

3. **skin_bundle_item**（套装包含皮肤关联表）
   - 套装与皮肤的多对多关系

4. **user_skin_purchase_record**（购买记录表）
   - 记录所有购买类型（普通/折扣/套装）
   - 用于限购验证和购买追踪

**新增字段：**
- `skin.stock` - 皮肤普通库存

### 二、核心服务抽象

1. **PriceCalculationService** - 价格计算服务抽象
   - `calculateSkinPrice()` - 计算皮肤折扣价
   - `calculateBundlePrice()` - 计算套装价格
   - `getActiveDiscount()` - 获取当前有效的折扣
   - `isDiscountValid()` - 折扣有效性验证

2. **StockService** - 并发安全库存管理
   - 使用数据库原子操作（`UPDATE ... WHERE stock >= quantity`）保证扣减安全
   - 支持皮肤、折扣、套装三种库存类型的增减

### 三、商店功能扩展（用户端）

**StoreServiceImpl 新增：**

1. **`buySkinWithDiscount()`** - 折扣购买
   - 验证折扣有效性、时间窗、限购数量
   - 并发安全扣减折扣库存
   - 记录购买记录

2. **`buySkinBundle()`** - 套装购买（原子性发放）
   - 验证套装时间窗、库存
   - 检查套装内所有皮肤用户均未拥有
   - 原子性发放：所有皮肤一次性发放，失败则回滚库存
   - @Transactional 事务保证

3. **`getBundlesStore()`** - 获取套装列表
   - 展示套装信息及包含的皮肤
   - 自动判断用户是否可购买

4. **`getSkinDiscountInfo()`** - 获取皮肤折扣详情

**旧接口保证不变：**
- `buySkin()` 原购买逻辑保持兼容，仅增加了普通库存扣减（当 stock > 0 时生效）
- 其余原有接口均未改动

**新API接口（StoreController）：**
- `POST /api/store/buy/skin/discount/` - 折扣购买
- `POST /api/store/buy/bundle/` - 套装购买
- `POST /api/store/get/all/bundles/` - 获取套装列表
- `POST /api/store/get/skin/discount/` - 获取折扣信息

### 四、后台管理功能

**AdminController 新增：**

**折扣管理：**
- `POST /api/admin/getAllSkinDiscountInfo/` - 折扣列表
- `POST /api/admin/create/skinDiscount/` - 创建折扣
- `POST /api/admin/update/skinDiscount/` - 更新折扣
- `POST /api/admin/delete/skinDiscount/` - 删除折扣

**套装管理：**
- `POST /api/admin/getAllSkinBundleInfo/` - 套装列表
- `POST /api/admin/create/skinBundle/` - 创建套装（支持 skinIds 逗号分隔）
- `POST /api/admin/update/skinBundle/` - 更新套装
- `POST /api/admin/delete/skinBundle/` - 删除套装

同时扩展了皮肤管理支持库存字段（`stock`）。

## 文件清单

### 新增文件

| 文件路径 | 说明 |
|---------|------|
| [SkinDiscount.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-10/backendcloud/backend/src/main/java/com/myweb/backend/pojo/SkinDiscount.java) | 限时折扣实体类 |
| [SkinBundle.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-10/backendcloud/backend/src/main/java/com/myweb/backend/pojo/SkinBundle.java) | 皮肤套装实体类 |
| [SkinBundleItem.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-10/backendcloud/backend/src/main/java/com/myweb/backend/pojo/SkinBundleItem.java) | 套装包含皮肤实体类 |
| [UserSkinPurchaseRecord.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-10/backendcloud/backend/src/main/java/com/myweb/backend/pojo/UserSkinPurchaseRecord.java) | 用户购买记录实体类 |
| [SkinDiscountMapper.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-10/backendcloud/backend/src/main/java/com/myweb/backend/mapper/SkinDiscountMapper.java) | 折扣Mapper |
| [SkinBundleMapper.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-10/backendcloud/backend/src/main/java/com/myweb/backend/mapper/SkinBundleMapper.java) | 套装Mapper |
| [SkinBundleItemMapper.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-10/backendcloud/backend/src/main/java/com/myweb/backend/mapper/SkinBundleItemMapper.java) | 套装皮肤关联Mapper |
| [UserSkinPurchaseRecordMapper.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-10/backendcloud/backend/src/main/java/com/myweb/backend/mapper/UserSkinPurchaseRecordMapper.java) | 购买记录Mapper |
| [PriceCalculationService.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-10/backendcloud/backend/src/main/java/com/myweb/backend/service/price/PriceCalculationService.java) | 价格计算服务接口 |
| [PriceCalculationServiceImpl.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-10/backendcloud/backend/src/main/java/com/myweb/backend/service/impl/price/PriceCalculationServiceImpl.java) | 价格计算服务实现 |
| [StockService.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-10/backendcloud/backend/src/main/java/com/myweb/backend/service/stock/StockService.java) | 库存管理服务接口 |
| [StockServiceImpl.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-10/backendcloud/backend/src/main/java/com/myweb/backend/service/impl/stock/StockServiceImpl.java) | 库存管理服务实现 |
| [V20260607__add_discount_and_bundle.sql](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-10/backendcloud/backend/src/main/resources/db/migration/V20260607__add_discount_and_bundle.sql) | 数据库迁移脚本 |

### 修改文件

| 文件路径 | 说明 |
|---------|------|
| [Skin.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-10/backendcloud/backend/src/main/java/com/myweb/backend/pojo/Skin.java) | 新增 stock 字段 |
| [SkinForm.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-10/backendcloud/backend/src/main/java/com/myweb/backend/utils/form/SkinForm.java) | 新增 stock 字段 |
| [StoreService.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-10/backendcloud/backend/src/main/java/com/myweb/backend/service/store/StoreService.java) | 新增4个方法 |
| [StoreServiceImpl.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-10/backendcloud/backend/src/main/java/com/myweb/backend/service/impl/store/StoreServiceImpl.java) | 实现新功能，旧接口兼容 |
| [StoreController.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-10/backendcloud/backend/src/main/java/com/myweb/backend/controller/store/StoreController.java) | 新增4个API |
| [AdminService.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-10/backendcloud/backend/src/main/java/com/myweb/backend/service/admin/AdminService.java) | 新增8个管理方法 |
| [AdminServerImpl.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-10/backendcloud/backend/src/main/java/com/myweb/backend/service/impl/admin/AdminServerImpl.java) | 实现管理功能 |
| [AdminController.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-10/backendcloud/backend/src/main/java/com/myweb/backend/controller/admin/AdminController.java) | 新增8个管理API |

## 关键技术点

1. **并发安全库存扣减**：使用数据库乐观锁机制 `UPDATE ... WHERE stock >= quantity` 原子操作，避免超卖

2. **事务保证原子性**：套装购买使用 `@Transactional` 注解，确保所有皮肤要么全部发放成功，要么全部回滚

3. **旧接口兼容性**：原有 `buySkin()` 接口逻辑保持不变，仅在设置了 stock 时才进行库存扣减，确保向后兼容

4. **折扣有效性验证**：自动校验时间窗、状态、库存等条件

5. **限购验证**：通过购买记录表统计用户购买数量，实现每人限购功能
