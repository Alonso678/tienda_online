package com.cdmx.accesorios.controller;

import com.cdmx.accesorios.model.Orden;
import com.cdmx.accesorios.model.Producto;
import com.cdmx.accesorios.repository.OrdenRepository;
import com.cdmx.accesorios.repository.ProductoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class TiendaController {

    private final ProductoRepository productoRepository;
    private final OrdenRepository ordenRepository;

    public TiendaController(ProductoRepository productoRepository, OrdenRepository ordenRepository) {
        this.productoRepository = productoRepository;
        this.ordenRepository = ordenRepository;
    }

    @GetMapping("/")
    public String index(Model model) {
        List<Producto> productosInmediatos = productoRepository.findByEsSobrePedido(false);
        List<Producto> productosCatalogo = productoRepository.findByEsSobrePedido(true);

        // Agrupar por categoría correctamente con ::getCategoria
        Map<String, List<Producto>> entregaInmediataPorCategoria = productosInmediatos.stream()
                .collect(Collectors.groupingBy(Producto::getCategoria));

        Map<String, List<Producto>> catalogoPorCategoria = productosCatalogo.stream()
                .collect(Collectors.groupingBy(Producto::getCategoria));

        model.addAttribute("inmediatasPorCategoria", entregaInmediataPorCategoria);
        model.addAttribute("catalogoPorCategoria", catalogoPorCategoria);

        return "index";
    }

    @GetMapping("/admin/stock")
    public String adminStock(Model model) {
        model.addAttribute("productos", productoRepository.findAll());
        model.addAttribute("producto", new Producto());
        return "admin_stock";
    }

    @PostMapping("/admin/stock/guardar")
    public String guardarProducto(@ModelAttribute Producto producto,
            @RequestParam(required = false) Integer cantidadAdicional,
            @RequestParam(required = false) MultipartFile imagenFile,
            RedirectAttributes redirectAttributes) throws IOException {

        // Manejo de la imagen en Base64
        if (imagenFile != null && !imagenFile.isEmpty()) {
            String base64Image = Base64.getEncoder().encodeToString(imagenFile.getBytes());
            String mimeType = imagenFile.getContentType(); // ej: image/png
            String imageUrl = "data:" + mimeType + ";base64," + base64Image;
            producto.setImagenUrl(imageUrl);
        } else if (producto.getId() != null) {
            // Si es edición y no se subió nueva imagen, conservamos la que ya tenía
            Producto productoExistente = productoRepository.findById(producto.getId()).orElse(null);
            if (productoExistente != null) {
                producto.setImagenUrl(productoExistente.getImagenUrl());
            }
        }

        // Lógica de stock adicional en visitas a CDMX
        if (producto.getId() != null) {
            Producto productoExistente = productoRepository.findById(producto.getId()).orElse(null);
            if (productoExistente != null && cantidadAdicional != null && cantidadAdicional > 0) {
                producto.setStockDisponible(productoExistente.getStockDisponible() + cantidadAdicional);
            }
        } else {
            if (producto.getStockDisponible() == null) {
                producto.setStockDisponible(0);
            }
        }

        if (producto.getEsSobrePedido() == null) {
            producto.setEsSobrePedido(false);
        }

        productoRepository.save(producto);
        redirectAttributes.addFlashAttribute("mensaje", "¡Producto y imagen guardados correctamente!");
        return "redirect:/admin/stock";
    }

    // @PostMapping("/admin/stock/guardar")
    // public String guardarProducto(@ModelAttribute Producto producto,
    // RedirectAttributes redirectAttributes) {
    // if (producto.getEsSobrePedido() == null) {
    // producto.setEsSobrePedido(false);
    // }
    // productoRepository.save(producto);
    // redirectAttributes.addFlashAttribute("mensaje", "¡Producto guardado
    // exitosamente!");
    // return "redirect:/admin/stock";
    // }

    @GetMapping("/admin/stock/eliminar/{id}")
    public String eliminarProducto(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productoRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("mensaje", "Producto eliminado correctamente.");
        return "redirect:/admin/stock";
    }

    @PostMapping("/orden/crear")
    public String crearOrden(@RequestParam Long productoId,
            @RequestParam Integer cantidad,
            @RequestParam String clienteNombre,
            @RequestParam String clienteTelefono,
            RedirectAttributes redirectAttributes) {
        Producto producto = productoRepository.findById(productoId).orElseThrow();

        BigDecimal total = producto.getPrecioPublico().multiply(BigDecimal.valueOf(cantidad));
        BigDecimal anticipo = BigDecimal.ZERO;

        Orden orden = new Orden();
        orden.setClienteNombre(clienteNombre);
        orden.setClienteTelefono(clienteTelefono);
        orden.setTotal(total);

        if (producto.getEsSobrePedido()) {
            orden.setTipoOrden("PREVENTA");
            orden.setAnticipo(total.multiply(BigDecimal.valueOf(0.5))); // 50% anticipo
            orden.setEstado("PENDIENTE_ANTICIPO");
        } else {
            orden.setTipoOrden("INMEDIATA");
            orden.setAnticipo(total); // 100% pago completo
            orden.setEstado("PAGADO");

            // Descontar stock inmediato
            if (producto.getStockDisponible() >= cantidad) {
                producto.setStockDisponible(producto.getStockDisponible() - cantidad);
                productoRepository.save(producto);
            } else {
                redirectAttributes.addFlashAttribute("error", "Stock insuficiente para entrega inmediata.");
                return "redirect:/";
            }
        }

        ordenRepository.save(orden);
        redirectAttributes.addFlashAttribute("mensaje",
                "¡Pedido registrado con éxito! Nos pondremos en contacto contigo.");
        return "redirect:/";
    }

    @GetMapping("/admin/ordenes")
    public String adminOrdenes(Model model) {
        model.addAttribute("ordenes", ordenRepository.findAll());
        return "admin_ordenes";
    }

    @PostMapping("/admin/ordenes/estado/{id}")
    public String actualizarEstadoOrden(@PathVariable Long id,
            @RequestParam String estado,
            RedirectAttributes redirectAttributes) {
        Orden orden = ordenRepository.findById(id).orElseThrow();
        orden.setEstado(estado);
        ordenRepository.save(orden);
        redirectAttributes.addFlashAttribute("mensaje", "¡Estado de la orden actualizado con éxito!");
        return "redirect:/admin/ordenes";
    }

    @GetMapping("/admin/stock/editar/{id}")
    public String editarProductoForm(@PathVariable Long id, Model model) {
        Producto producto = productoRepository.findById(id).orElseThrow();
        model.addAttribute("productos", productoRepository.findAll());
        model.addAttribute("producto", producto);
        return "admin_stock";
    }

}
