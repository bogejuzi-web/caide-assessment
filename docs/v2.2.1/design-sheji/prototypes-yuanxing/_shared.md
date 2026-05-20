# 原型公共约定

## CDN 引入（每个 HTML 文件 head 中复制）

```html
<!-- Tailwind CSS -->
<script src="https://cdn.tailwindcss.com"></script>
<!-- Alpine.js -->
<script src="https://cdn.jsdelivr.net/npm/alpinejs@3.x.x/dist/cdn.min.js" defer></script>
```

## H5 端主题色配置

```html
<script>
tailwind.config = {
  theme: {
    extend: {
      colors: {
        primary: '#07c160',
        'primary-dark': '#06ad56',
        'primary-light': '#e8f8ef',
      }
    }
  }
}
</script>
```

## PC 端主题色配置

```html
<script>
tailwind.config = {
  theme: {
    extend: {
      colors: {
        primary: '#00897B',
        'primary-dark': '#00695C',
        'primary-light': '#e0f2f1',
      }
    }
  }
}
</script>
```

## 文件命名规范
- H5 端：`h5/01-entry.html` ~ `h5/06-supplement.html`
- PC 端：`pc/01-pending-list.html`、`pc/02-detail.html`、`pc/03-scheme.html`

## 页面跳转规范
- 使用相对路径 `href="02-questionnaire.html"`（同目录内跳转）
- 跨端跳转：`href="../pc/01-pending-list.html"`
