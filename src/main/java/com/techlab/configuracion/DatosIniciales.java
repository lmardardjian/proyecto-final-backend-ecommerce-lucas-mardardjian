package com.techlab.configuracion;

import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.techlab.productos.model.Categoria;
import com.techlab.productos.model.Producto;
import com.techlab.productos.repository.CategoriaRepository;
import com.techlab.productos.repository.ProductoRepository;
import com.techlab.usuarios.model.Usuario;
import com.techlab.usuarios.repository.UsuarioRepository;

// Carga datos de ejemplo al arrancar la API, solo si la base está vacía:
// el usuario 1 (el que usa el front para hacer pedidos), las categorías y el catálogo.
// Si ya hay datos no hace nada, así no duplica ni pisa lo que se haya cargado.
// CommandLineRunner: Spring ejecuta run() una vez, cuando la aplicación terminó de arrancar.
@Component
public class DatosIniciales implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public DatosIniciales(UsuarioRepository usuarioRepository, CategoriaRepository categoriaRepository,
            ProductoRepository productoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            usuarioRepository.save(new Usuario("Cliente de Constantinopla", "cliente@libreriaconstantinopla.com"));
            System.out.println("Datos iniciales: se creó el usuario 1.");
        }

        if (categoriaRepository.count() == 0 && productoRepository.count() == 0) {
            cargarCatalogo();
        }
    }

    private void cargarCatalogo() {
        Map<String, Categoria> categorias = new HashMap<>();
        for (String nombre : new String[] { "Clásicos", "Fantasía", "Distopía", "Deportes" }) {
            categorias.put(nombre, categoriaRepository.save(new Categoria(nombre)));
        }

        // Clásicos
        libro("El conde de Montecristo", "Alexandre Dumas",
                "Traicionado y encerrado durante años, Edmundo Dantès vuelve con una fortuna y un plan de venganza.",
                21000, 10, categorias.get("Clásicos"),
                tapa("id/10412262"));
        libro("Orgullo y prejuicio", "Jane Austen",
                "Elizabeth Bennet y el señor Darcy se miden con ironía en una historia sobre primeras impresiones.",
                16500, 12, categorias.get("Clásicos"),
                tapa("id/13574150"));
        libro("Emma", "Jane Austen",
                "Una joven segura de su talento para armar parejas descubre que entiende menos de lo que cree, empezando por su propio corazón.",
                16500, 8, categorias.get("Clásicos"),
                tapa("isbn/9788420666556"));
        libro("Sentido y sensibilidad", "Jane Austen",
                "Dos hermanas, una prudente y otra apasionada, enfrentan el amor y la pérdida a su manera.",
                16500, 7, categorias.get("Clásicos"),
                tapa("id/10450935"));
        libro("Odisea", "Homero",
                "El largo regreso de Ulises a Ítaca, entre monstruos, dioses y tentaciones.",
                18000, 9, categorias.get("Clásicos"),
                tapa("id/13448748"));
        // Sin stock: para mostrar el botón "Sin stock" del front.
        libro("Alicia en el país de las maravillas", "Lewis Carroll",
                "Alicia sigue a un conejo apurado y cae en un mundo donde la lógica funciona al revés.",
                14500, 0, categorias.get("Clásicos"),
                tapa("id/11165954"));

        // Fantasía
        libro("Harry Potter y la piedra filosofal", "J. K. Rowling",
                "Harry descubre en su cumpleaños número once que es mago y entra a Hogwarts.",
                22000, 20, categorias.get("Fantasía"),
                tapa("isbn/9788478884452"));
        libro("Harry Potter y la cámara secreta", "J. K. Rowling",
                "Una voz en las paredes y ataques misteriosos ponen en peligro a los alumnos de Hogwarts.",
                22000, 15, categorias.get("Fantasía"),
                tapa("isbn/9788478884957"));
        libro("Harry Potter y el prisionero de Azkaban", "J. K. Rowling",
                "Un prisionero escapa de Azkaban y todos creen que viene por Harry.",
                23500, 15, categorias.get("Fantasía"),
                tapa("isbn/9788478885190"));
        libro("Harry Potter y el cáliz de fuego", "J. K. Rowling",
                "Harry queda elegido para un torneo mágico peligroso en el que nunca se anotó.",
                26000, 12, categorias.get("Fantasía"),
                tapa("isbn/9788478886456"));
        libro("Harry Potter y la Orden del Fénix", "J. K. Rowling",
                "Nadie le cree a Harry, y él arma en secreto su propio grupo para prepararse.",
                28000, 10, categorias.get("Fantasía"),
                tapa("isbn/9788478888849"));
        libro("Harry Potter y el misterio del príncipe", "J. K. Rowling",
                "Dumbledore le muestra a Harry el pasado de Voldemort para entender cómo vencerlo.",
                26000, 10, categorias.get("Fantasía"),
                tapa("isbn/9788478889907"));
        // Poco stock: para probar el error de stock insuficiente desde el front.
        libro("Harry Potter y las reliquias de la Muerte", "J. K. Rowling",
                "Lejos de Hogwarts, Harry, Ron y Hermione salen a buscar lo que puede terminar la guerra.",
                28000, 2, categorias.get("Fantasía"),
                tapa("id/14171609"));

        // Distopía
        libro("Balada de pájaros cantores y serpientes", "Suzanne Collins",
                "Panem, sesenta y cuatro años antes de Katniss: el joven Coriolanus Snow es mentor en los décimos Juegos.",
                24000, 6, categorias.get("Distopía"),
                tapa("id/10129068"));
        libro("Amanecer en la cosecha", "Suzanne Collins",
                "Los Juegos del Vasallaje vistos por un joven tributo del Distrito 12.",
                25500, 5, categorias.get("Distopía"),
                tapa("isbn/9788427252776"));
        libro("Los Juegos del Hambre", "Suzanne Collins",
                "Katniss se ofrece como tributo en lugar de su hermana en un reality donde solo uno sobrevive.",
                19500, 18, categorias.get("Distopía"),
                tapa("isbn/9788427202122"));
        libro("En llamas", "Suzanne Collins",
                "Tras ganar, Katniss se convierte en un símbolo que el Capitolio quiere apagar.",
                19500, 14, categorias.get("Distopía"),
                tapa("isbn/9788427202139"));
        libro("Sinsajo", "Suzanne Collins",
                "La rebelión estalla y Katniss tiene que decidir de qué lado pelea y por qué.",
                19500, 11, categorias.get("Distopía"),
                tapa("isbn/9788427202146"));

        // Deportes
        libro("Gol 1: ¡Nace un gran equipo!", "Luigi Garlando",
                "Un grupo de chicos de barrio arma un equipo de fútbol con un entrenador muy especial.",
                13500, 16, categorias.get("Deportes"), "");

        System.out.println("Datos iniciales: se cargaron " + categoriaRepository.count() + " categorías y "
                + productoRepository.count() + " libros.");
    }

    // Guarda un libro. La descripción empieza con el autor.
    // Con imagenUrl vacío, el front muestra su imagen por defecto.
    private void libro(String titulo, String autor, String resumen, double precio, int stock, Categoria categoria,
            String imagenUrl) {
        String descripcion = autor + ". " + resumen;
        productoRepository.save(new Producto(titulo, descripcion, precio, stock, imagenUrl, categoria));
    }

    // URL de la tapa en Open Library (servicio gratuito de tapas de libros).
    // codigo es "isbn/<ISBN de la edición>" o "id/<número de tapa en Open Library>".
    private String tapa(String codigo) {
        return "https://covers.openlibrary.org/b/" + codigo + "-L.jpg";
    }
}
