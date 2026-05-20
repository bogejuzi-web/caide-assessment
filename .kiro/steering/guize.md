---
inclusion: auto
---
# .html 原型页面功能注释规范

## 说明
- 每个原型页面（`docs/**/prototypes-yuanxing/**/*.html`）都应包含功能注释组件
- 新建页面时由 hook `auto-inject-notes` 自动插入并填充
- 页面修改时由 hook `auto-update-notes` 自动更新注释内容
- 注释内容需根据页面实际功能填写，参考 PRD 文档确保准确

## 功能注释模板

将以下代码插入到页面 `</body>` 标签之前：

```html
<!-- 功能注释 - 悬浮按钮 -->
<div onclick="document.getElementById('noteModal').style.display='block'" style="position:fixed;right:30px;bottom:30px;z-index:9998;width:60px;height:60px;background:#ef4444;border-radius:50%;display:flex;align-items:center;justify-content:center;cursor:pointer;box-shadow:0 4px 12px rgba(0,0,0,0.2);">
  <span style="color:#fff;font-size:12px;">功能注释</span>
</div>

<!-- 功能注释 - 可拖拽弹窗 -->
<div id="noteModal" style="display:none;position:fixed;top:50%;left:50%;transform:translate(-50%,-50%);z-index:9999;background:#fff;border-radius:10px;width:340px;max-height:80vh;overflow-y:auto;box-shadow:0 8px 24px rgba(0,0,0,0.2);padding:16px;">
  <div id="noteModalHeader" style="display:flex;justify-content:space-between;align-items:center;margin-bottom:12px;cursor:move;user-select:none;">
    <span style="font-size:14px;font-weight:600;color:#333;">功能注释</span>
    <span onclick="document.getElementById('noteModal').style.display='none'" style="cursor:pointer;font-size:18px;color:#999;">&times;</span>
  </div>
  <div style="margin-bottom:10px;padding:8px;background:#fee2e2;border:1px solid #fca5a5;border-radius:6px;font-size:12px;color:#991b1b;line-height:1.8;">
    📌 需求说明<br>❶ （根据页面功能自动填充）<br>❷ （根据页面功能自动填充）<br>❸ （根据页面功能自动填充）
  </div>
  <div style="margin-bottom:10px;padding:8px;background:#dbeafe;border:1px solid #93c5fd;border-radius:6px;font-size:12px;color:#1e40af;line-height:1.8;">
    🔗 交互说明<br>❶ （根据页面交互自动填充）<br>❷ （根据页面交互自动填充）<br>❸ （根据页面交互自动填充）
  </div>
  <div style="padding:8px;background:#fef3c7;border:1px solid #fbbf24;border-radius:6px;font-size:12px;color:#92400e;line-height:1.8;">
    ⚠️ 逻辑说明<br>❶ （根据页面逻辑自动填充）<br>❷ （根据页面逻辑自动填充）<br>❸ （根据页面逻辑自动填充）
  </div>
</div>

<!-- 功能注释 - 拖拽脚本 -->
<script>
(function(){
  var modal = document.getElementById('noteModal');
  var header = document.getElementById('noteModalHeader');
  var offsetX = 0, offsetY = 0, isDragging = false;
  header.addEventListener('mousedown', function(e){
    isDragging = true;
    if(modal.style.transform){
      var rect = modal.getBoundingClientRect();
      modal.style.top = rect.top + 'px';
      modal.style.left = rect.left + 'px';
      modal.style.transform = 'none';
    }
    offsetX = e.clientX - modal.getBoundingClientRect().left;
    offsetY = e.clientY - modal.getBoundingClientRect().top;
    e.preventDefault();
  });
  document.addEventListener('mousemove', function(e){
    if(!isDragging) return;
    modal.style.left = (e.clientX - offsetX) + 'px';
    modal.style.top = (e.clientY - offsetY) + 'px';
  });
  document.addEventListener('mouseup', function(){
    isDragging = false;
  });
})();
</script>
```

## 填充规则
- 📌 需求说明：2-3 条，描述页面核心功能需求，参考 PRD 对应章节
- 🔗 交互说明：2-3 条，描述页面交互逻辑（按钮、筛选、联动等）
- ⚠️ 逻辑说明：2-3 条，描述业务规则、数据计算公式、边界条件