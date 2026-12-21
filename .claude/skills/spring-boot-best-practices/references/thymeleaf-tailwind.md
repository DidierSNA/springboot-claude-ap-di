# Thymeleaf + Tailwind layout (web monolith)

Plain Thymeleaf fragments with no extra layout-dialect dependency. The layout takes the page
title and the page content as fragment parameters.

```
src/main/resources/templates/
├── layouts/base.html
├── fragments/header.html     (header + nav)
├── fragments/footer.html
└── products/list.html, products/form.html …   (one folder per resource)
```

Tailwind is loaded with the official browser build from the CDN, so no Node build is needed in a
course project. If the user wants a production build, mention the Tailwind CLI as the next step.

## layouts/base.html

```html
<!DOCTYPE html>
<html lang="es" xmlns:th="http://www.thymeleaf.org"
      th:fragment="layout(title, content)">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title th:replace="${title}">App</title>
    <script src="https://cdn.jsdelivr.net/npm/@tailwindcss/browser@4"></script>
</head>
<body class="min-h-screen flex flex-col bg-slate-50 text-slate-800">
    <header th:replace="~{fragments/header :: header}"></header>

    <main class="flex-1 w-full max-w-5xl mx-auto px-4 py-8">
        <th:block th:replace="${content}"></th:block>
    </main>

    <footer th:replace="~{fragments/footer :: footer}"></footer>
</body>
</html>
```

## fragments/header.html

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<body>
<header th:fragment="header" class="bg-slate-900 text-white">
    <div class="max-w-5xl mx-auto px-4 py-4 flex items-center justify-between">
        <a th:href="@{/}" class="text-lg font-semibold">App</a>
        <nav aria-label="Principal">
            <ul class="flex gap-6 text-sm">
                <li><a th:href="@{/}" class="hover:text-sky-300">Inicio</a></li>
                <li><a th:href="@{/products}" class="hover:text-sky-300">Productos</a></li>
            </ul>
        </nav>
    </div>
</header>
</body>
</html>
```

## fragments/footer.html

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<body>
<footer th:fragment="footer" class="border-t border-slate-200 bg-white">
    <div class="max-w-5xl mx-auto px-4 py-4 text-center text-sm text-slate-500">
        &copy; <span th:text="${#temporals.format(#temporals.createNow(), 'yyyy')}">2026</span> App
    </div>
</footer>
</body>
</html>
```

## A page — products/list.html

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org"
      th:replace="~{layouts/base :: layout(~{::title}, ~{::section})}">
<head><title>Productos</title></head>
<body>
<section>
    <div class="flex items-center justify-between mb-6">
        <h1 class="text-2xl font-bold">Productos</h1>
        <a th:href="@{/products/new}"
           class="rounded bg-sky-600 px-4 py-2 text-white hover:bg-sky-700">Nuevo</a>
    </div>
    <table class="w-full bg-white rounded shadow text-left">
        <thead class="bg-slate-100">
            <tr><th class="p-3">Nombre</th><th class="p-3">Precio</th></tr>
        </thead>
        <tbody>
            <tr th:each="p : ${products}" class="border-t">
                <td class="p-3" th:text="${p.name()}">Nombre</td>
                <td class="p-3" th:text="${p.price()}">0.00</td>
            </tr>
        </tbody>
    </table>
</section>
</body>
</html>
```

Forms bind to the DTO record: `th:object="${product}"`, `th:field="*{name}"`, and show
`th:errors="*{name}"` messages.

## View controller — controllers/ProductViewController.java

Same service contract as the REST controller; only DTOs reach the template.

```java
@Controller
@RequestMapping("/products")
public class ProductViewController {

    private final ProductService service;

    public ProductViewController(ProductService service) { this.service = service; }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("products", service.findAll());
        return "products/list";
    }

    @GetMapping("/new")
    public String form(Model model) {
        model.addAttribute("product", new ProductDto(null, "", "", null));
        return "products/form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute("product") ProductDto product, BindingResult result) {
        if (result.hasErrors()) return "products/form";
        service.create(product);
        return "redirect:/products";
    }
}
```
