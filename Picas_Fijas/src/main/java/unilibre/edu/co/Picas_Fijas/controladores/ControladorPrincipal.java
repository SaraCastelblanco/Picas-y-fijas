package unilibre.edu.co.Picas_Fijas.controladores;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import unilibre.edu.co.Picas_Fijas.dto.PartidaDto;
import unilibre.edu.co.Picas_Fijas.dto.UsuarioDto;
import unilibre.edu.co.Picas_Fijas.servicios.ServicioJuego;
import unilibre.edu.co.Picas_Fijas.servicios.ServicioUsuario;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class ControladorPrincipal {

    private final ServicioUsuario servicioUsuario;
    private final ServicioJuego servicioJuego;

    @GetMapping("/")
    public String index(HttpSession session, Model model) {
        UsuarioDto usuario = (UsuarioDto) session.getAttribute("usuario");
        if (usuario != null) {
            return "redirect:/juego";
        }
        model.addAttribute("avatares", getAvatares());
        return "index";
    }

    @PostMapping("/registrar")
    public String registrar(@RequestParam String nombre,
                            @RequestParam String avatar,
                            HttpSession session,
                            RedirectAttributes redirectAttrs) {
        try {
            UsuarioDto usuario = servicioUsuario.registrar(nombre, avatar);
            session.setAttribute("usuario", usuario);
            redirectAttrs.addFlashAttribute("exito", "¡Bienvenido, " + usuario.getNombre() + "! 🎉");
            return "redirect:/juego";
        } catch (IllegalArgumentException e) {
            redirectAttrs.addFlashAttribute("error", e.getMessage());
            return "redirect:/";
        }
    }

    @PostMapping("/login")
    public String login(@RequestParam String nombre,
                        HttpSession session,
                        RedirectAttributes redirectAttrs) {
        try {
            UsuarioDto usuario = servicioUsuario.obtenerPorNombre(nombre);
            session.setAttribute("usuario", usuario);
            return "redirect:/juego";
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "Usuario no encontrado. ¿Quieres registrarte?");
            return "redirect:/";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/juego")
    public String menuJuego(HttpSession session, Model model) {
        UsuarioDto usuario = (UsuarioDto) session.getAttribute("usuario");
        if (usuario == null) return "redirect:/";

        List<PartidaDto> historial = servicioJuego.historialUsuario(usuario.getId());
        model.addAttribute("usuario", usuario);
        model.addAttribute("historial", historial);
        return "juego";
    }

    @PostMapping("/juego/nueva")
    public String nuevaPartida(HttpSession session, RedirectAttributes redirectAttrs) {
        UsuarioDto usuario = (UsuarioDto) session.getAttribute("usuario");
        if (usuario == null) return "redirect:/";

        PartidaDto partida = servicioJuego.iniciarPartida(usuario.getId());
        return "redirect:/juego/partida/" + partida.getId();
    }

    @GetMapping("/juego/partida/{id}")
    public String verPartida(@PathVariable Long id,
                             HttpSession session,
                             Model model) {
        UsuarioDto usuario = (UsuarioDto) session.getAttribute("usuario");
        if (usuario == null) return "redirect:/";

        PartidaDto partida = servicioJuego.obtenerPartida(id);
        model.addAttribute("usuario", usuario);
        model.addAttribute("partida", partida);
        model.addAttribute("error", model.asMap().get("error"));
        return "partida";
    }

    @PostMapping("/juego/partida/{id}/intentar")
    public String intentar(@PathVariable Long id,
                           @RequestParam String numero,
                           HttpSession session,
                           RedirectAttributes redirectAttrs) {
        UsuarioDto usuario = (UsuarioDto) session.getAttribute("usuario");
        if (usuario == null) return "redirect:/";

        try {
            ServicioJuego.ResultadoIntento resultado = servicioJuego.procesarIntento(id, numero);
            if (resultado.gano) {
                redirectAttrs.addFlashAttribute("gano", true);
                redirectAttrs.addFlashAttribute("intentosFinal", resultado.partida.getIntentos());
            }
        } catch (IllegalArgumentException e) {
            redirectAttrs.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/juego/partida/" + id;
    }

    @GetMapping("/historial")
    public String historial(HttpSession session, Model model) {
        UsuarioDto usuario = (UsuarioDto) session.getAttribute("usuario");
        if (usuario == null) return "redirect:/";

        List<PartidaDto> historial = servicioJuego.historialUsuario(usuario.getId());
        model.addAttribute("usuario", usuario);
        model.addAttribute("historial", historial);
        return "historial";
    }


    @GetMapping("/check-nombre")
    @ResponseBody
    public boolean checkNombre(@RequestParam String nombre) {
        if (nombre == null || nombre.trim().length() < 3) {
            return false; // No se considera nombre válido, no existe
        }
        return servicioUsuario.existeNombre(nombre);
    }

    private List<String> getAvatares() {
        return List.of("🐱", "🐶", "🦊", "🐼", "🦁", "🐯", "🐨", "🐸",
                "🦄", "🐲", "🤖", "👾", "🎮", "🧠", "🔥", "⭐",
                "🎯", "🚀", "💎", "🌈");
    }

}