package com.tienda.controller;

import com.tienda.service.CategoriaService;
import com.tienda.service.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class IndexController {

    // Las últimas versiones de Spring recomiendan final + constructor en lugar de @Autowired
    private final ProductoService productoService;
    private final CategoriaService categoriaService;

    public IndexController(ProductoService productoService, CategoriaService categoriaService) {
        this.productoService = productoService;
        this.categoriaService = categoriaService;
    }

    @GetMapping("/")
    public String cargarPaginaInicio(Model model) {
        model.addAttribute("productos", productoService.getProductos(true));
        model.addAttribute("categorias", categoriaService.getCategorias(true));
        return "/index";
    }

    // Semana 8: /consultas/listado ahora lo atiende ConsultaController
    // (las rutas literales tienen prioridad sobre /consultas/{idCategoria}).

    @GetMapping("/consultas/{idCategoria}")
    public String listado(@PathVariable("idCategoria") Integer idCategoria, Model model) {
        model.addAttribute("idCategoriaActual", idCategoria);
        var categoriaOptional = categoriaService.getCategoria(idCategoria);
        if (categoriaOptional.isEmpty()) {
            // Puede ser que no exista la categoría buscada...
            model.addAttribute("productos", java.util.Collections.emptyList());
        } else {
            // Sólo los productos activos de esa categoría
            var productos = categoriaOptional.get().getProductos().stream()
                    .filter(p -> p.isActivo()).toList();
            model.addAttribute("productos", productos);
        }
        model.addAttribute("categorias", categoriaService.getCategorias(true));
        return "/index";
    }
}
