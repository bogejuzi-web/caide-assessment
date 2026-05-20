# 需求文档：v2.3 服务扩展与结算管理

## 简介

v2.3 版本围绕服务灵活性和财务结算两大方向进行升级。通过服务类别标记和通用服务工单，解决现有服务类型固定、无法灵活承接非标服务的问题；通过结算管理模块，实现供应商和甲方两个方向的工单统计导出，为线下财务结算提供数据支撑。

---

## 词汇表

| 术语 | 说明 |
|------|------|
| 服务标签 | 在服务管理列表中为每个服务维护的分类标签，一个服务可有多个标签，用于区分服务用途 |
| 通用工单 | 新增的兜底型工单类型，承接无特殊要求的所有服务，表单走万能表单配置 |
| 供应商结算 | 我方向供应商付费方向的结算，按已完成工单汇总 |
| 甲方结算 | 合作方（保险公司）向我方付费方向的结算，支持按会员数/按项目/按服务量三种方式 |
| ERP编号 | 供应商在外部财务系统中的唯一标识，用于结算单与财务系统对接 |

---

## 需求

### 需求 1：服务管理中维护服务标签

**用户故事：** 作为管理员，我希望在服务管理列表中直接为每个服务添加标签，以便对服务进行分类标记。

#### 验收标准

1. THE Service_Service SHALL 在服务管理列表页中，每个服务行右侧新增标签操作区，展示该服务已添加的标签。
2. THE Service_Service SHALL 支持点击新增按钮为当前服务添加标签，标签名称为自由文本输入。
3. THE Service_Service SHALL 支持一个服务添加多个标签。
4. THE Service_Service SHALL 支持点击已有标签的编辑按钮修改标签名称。
5. THE Service_Service SHALL 支持点击已有标签的删除按钮移除该标签。

---

### 需求 2：产品管理中选择服务类别

**用户故事：** 作为管理员，我希望在产品管理中为每个服务选择已维护的标签作为服务类别，以便客服创建工单时能快速识别服务分类。

#### 验收标准

1. THE Product_Service SHALL 在编辑产品的组合服务区域，为每个服务提供"服务类别"下拉选择器，数据来源为该服务在服务管理中已维护的标签列表。
2. THE Product_Service SHALL 将服务类别跟随单个服务保存，不同服务可选择不同类别。
3. IF 服务类别未选择，THEN THE Product_Service SHALL 允许保存，该字段非必填。
4. WHEN 编辑已有产品时，THE Product_Service SHALL 回显已保存的服务类别。
5. WHEN 删除某个服务时，THE Product_Service SHALL 同步删除其关联的服务类别选择。
6. IF 服务管理中新增了标签，THEN THE Product_Service SHALL 在下拉选择器中实时可见新标签。

---

### 需求 3：创建工单时展示服务类别

**用户故事：** 作为客服，我希望创建工单选择核销产品或项目后能看到服务类别标签，以便快速了解当前服务的分类。

#### 验收标准

1. WHEN 客服选择核销产品或项目时，THE WorkOrder_Service SHALL 自动查询该产品下所有服务已关联的服务类别标签。
2. THE WorkOrder_Service SHALL 以只读标签（Tag）形式展示服务类别，不可编辑。
3. IF 产品下多个服务选择了不同类别，THEN THE WorkOrder_Service SHALL 并列展示所有类别标签（去重）。
4. IF 某服务未选择类别，THEN THE WorkOrder_Service SHALL 不为该服务生成标签。
5. WHEN 切换核销产品或项目时，THE WorkOrder_Service SHALL 实时刷新标签区域。

---

### 需求 4：通用服务工单

**用户故事：** 作为客服，我希望有一个通用工单类型来处理无特殊要求的服务请求，以便灵活承接各类非标服务。

#### 验收标准

1. THE GeneralOrder_Service SHALL 在工单管理导航下新增"通用工单"菜单项，与救援工单、电话医生工单等并列。
2. THE GeneralOrder_Service SHALL 提供通用工单列表页，支持按状态、项目、服务类别、时间范围筛选。
3. WHEN 创建通用工单时，THE GeneralOrder_Service SHALL 要求客服选择服务类别标签。
4. THE GeneralOrder_Service SHALL 使用万能表单动态配置表单字段，由项目+服务类型维度决定字段内容。
5. THE GeneralOrder_Service SHALL 复用现有工单状态流转逻辑：已提交 → 处理中 → 已完成/已取消。
6. WHEN 工单状态为已提交时，THE GeneralOrder_Service SHALL 支持接单操作，状态变为处理中。
7. WHEN 工单状态为处理中时，THE GeneralOrder_Service SHALL 支持保存并持续跟进、完成工单、取消工单操作。
8. WHEN 执行取消工单或完成工单操作时，THE GeneralOrder_Service SHALL 弹出二次确认弹窗。
9. WHEN 工单状态为已完成或已取消时，THE GeneralOrder_Service SHALL 将页面设为只读，隐藏操作按钮。

---

### 需求 5：供应商管理新增ERP编号

**用户故事：** 作为管理员，我希望在供应商信息中记录ERP编号，以便结算单导出后能与财务系统对接。

#### 验收标准

1. THE Supplier_Service SHALL 在供应商新增/编辑弹窗中，联系人字段上方新增"ERP编号"文本输入框。
2. THE Supplier_Service SHALL 将ERP编号设为非必填字段。
3. THE Supplier_Service SHALL 在供应商列表页新增"ERP编号"列展示。
4. WHEN 编辑已有供应商时，THE Supplier_Service SHALL 回显已保存的ERP编号。
5. IF ERP编号未填写，THEN THE Supplier_Service SHALL 在列表中该列显示为空。

---

### 需求 6：供应商结算

**用户故事：** 作为管理员，我希望按供应商或项目维度汇总已完成工单并导出结算单，以便与供应商进行费用核对。

#### 验收标准

1. THE Settlement_Service SHALL 在业务控制台新增"结算管理"一级菜单，下设"供应商结算"和"甲方结算"子菜单。
2. THE Settlement_Service SHALL 提供供应商结算单列表页，支持按供应商、项目、结算周期筛选。
3. WHEN 生成结算单时，THE Settlement_Service SHALL 要求选择结算维度（按供应商/按项目）和结算周期（起止日期）。
4. THE Settlement_Service SHALL 同时提供供应商和项目两个下拉选择器作为可选筛选条件，用于缩小工单汇总范围。
5. THE Settlement_Service SHALL 根据所选结算维度决定结算单的汇总口径（按供应商汇总或按项目汇总）。
6. THE Settlement_Service SHALL 自动汇总结算周期内所有已完成工单，生成结算单。
7. IF 周期内无已完成工单，THEN THE Settlement_Service SHALL 提示"所选范围内无已完成工单，无法生成结算单"。
8. THE Settlement_Service SHALL 在结算单详情中展示汇总信息（维度对象名称/ERP编号/结算周期/工单总数）和工单明细列表。
9. THE Settlement_Service SHALL 支持将结算单导出为Excel文件，包含汇总信息和全部工单明细。
10. THE Settlement_Service SHALL 在导出Excel中包含供应商ERP编号字段。
11. THE Settlement_Service SHALL 不含金额字段，结算单以工单数量和明细为核心内容。

---

### 需求 7：甲方结算

**用户故事：** 作为管理员，我希望按不同结算方式汇总合作方的服务数据并导出结算单，以便与保险公司进行费用核对。

#### 验收标准

1. THE ClientSettlement_Service SHALL 提供甲方结算单列表页，支持按合作方、项目、结算方式、结算周期筛选。
2. WHEN 生成结算单时，THE ClientSettlement_Service SHALL 要求选择合作方（企业）、项目、结算周期和结算方式。
3. THE ClientSettlement_Service SHALL 支持三种结算方式：按会员数、按项目、按实际发生服务量。
4. THE ClientSettlement_Service SHALL 由操作人员在生成结算单时选择结算方式。
5. WHEN 选择合作方时，THE ClientSettlement_Service SHALL 联动筛选该合作方下的项目列表。
6. WHEN 切换合作方时，THE ClientSettlement_Service SHALL 清空已选项目。

**按会员数结算：**

7. WHEN 结算方式为按会员数时，THE ClientSettlement_Service SHALL 统计所选项目的总备案会员数。
8. THE ClientSettlement_Service SHALL 在详情中展示会员明细列表（会员编号/姓名/手机号/身份证号/备案时间/状态）。
9. IF 项目无备案会员，THEN THE ClientSettlement_Service SHALL 提示"所选项目无备案会员"。

**按项目结算：**

10. WHEN 结算方式为按项目时，THE ClientSettlement_Service SHALL 以项目为单位生成结算单，不关心具体工单数量。
11. THE ClientSettlement_Service SHALL 在详情中展示项目基本信息（项目编号/名称/关联企业/有效期/配置产品/备案会员数）。

**按实际发生服务量结算：**

12. WHEN 结算方式为按实际发生服务量时，THE ClientSettlement_Service SHALL 汇总结算周期内所有已完成工单数。
13. THE ClientSettlement_Service SHALL 在详情中展示工单明细列表（工单号/会员姓名/服务类型/服务类别/供应商/创建时间/完成时间）。
14. IF 周期内无已完成工单，THEN THE ClientSettlement_Service SHALL 提示"所选范围内无已完成工单"。

**通用：**

15. THE ClientSettlement_Service SHALL 支持将结算单导出为Excel文件，不含金额。
16. THE ClientSettlement_Service SHALL 导出完整数据，不受页面分页限制。
17. THE ClientSettlement_Service SHALL 在结算单列表的"统计数值"列根据结算方式动态展示：按会员数显示人数、按项目显示"—"、按服务量显示工单数。
