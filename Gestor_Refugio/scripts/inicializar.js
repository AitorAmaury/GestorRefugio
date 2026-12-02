// Script de inicializacion de la base de datos del refugio de animales.
// Borra las colecciones, las crea de nuevo con los datos iniciales y crea los indices.

// Uso con mongosh:
//   mongosh --file scripts/inicializar.js
// Tambien se puede pegar entero en la consola de mongosh integrada en MongoDB Compass.

const bd = db.getSiblingDB("refugio_animales");

// Se borran las colecciones para empezar siempre desde cero
bd.refugio.drop();
bd.animales.drop();
bd.adoptantes.drop();
bd.adopciones.drop();

// Coleccion refugio: un unico documento con los datos del refugio
bd.refugio.insertMany([
    {
        _id: 1,
        nombre: "Refugio Patas Felices",
        razonSocial: "Asociacion Protectora Patas Felices",
        cif: "G01234567",
        fechaApertura: ISODate("2015-04-12T00:00:00Z"),
        direccion: {
            calle: "Calle Los Olmos 12",
            codigoPostal: "01008",
            ciudad: "Vitoria-Gasteiz",
            provincia: "Alava"
        },
        contacto: {
            telefono: "945000000",
            email: "info@patasfelices.example"
        }
    }
]);

// Coleccion animales: el historial medico va embebido como array
bd.animales.insertMany([
    {
        _id: 1,
        nombre: "Luna",
        especie: "Perro",
        raza: "Labrador",
        edad: 3,
        sexo: "Hembra",
        descripcion: "Perra carinosa y muy activa, se lleva bien con ninos",
        fechaIngreso: ISODate("2025-02-10T00:00:00Z"),
        estado: "adoptado",
        eliminado: false,
        historialMedico: [
            { fecha: ISODate("2025-02-12T00:00:00Z"), tipo: "Vacunacion", descripcion: "Vacuna polivalente y antirrabica", veterinario: "Dra. Ruiz" },
            { fecha: ISODate("2025-02-28T00:00:00Z"), tipo: "Esterilizacion", descripcion: "Operacion sin complicaciones", veterinario: "Dra. Ruiz" }
        ]
    },
    {
        _id: 2,
        nombre: "Max",
        especie: "Perro",
        raza: "Pastor Aleman",
        edad: 5,
        sexo: "Macho",
        descripcion: "Perro tranquilo, necesita espacio para correr",
        fechaIngreso: ISODate("2025-05-20T00:00:00Z"),
        estado: "disponible",
        eliminado: false,
        historialMedico: [
            { fecha: ISODate("2025-05-22T00:00:00Z"), tipo: "Desparasitacion", descripcion: "Tratamiento interno y externo", veterinario: "Dr. Garcia" }
        ]
    },
    {
        _id: 3,
        nombre: "Misu",
        especie: "Gato",
        raza: "Europeo",
        edad: 2,
        sexo: "Hembra",
        descripcion: "Gata timida que se acostumbra rapido a la casa",
        fechaIngreso: ISODate("2025-09-03T00:00:00Z"),
        estado: "reservado",
        eliminado: false,
        historialMedico: [
            { fecha: ISODate("2025-09-05T00:00:00Z"), tipo: "Vacunacion", descripcion: "Vacuna trivalente felina", veterinario: "Dra. Ruiz" }
        ]
    },
    {
        _id: 4,
        nombre: "Toby",
        especie: "Perro",
        raza: "Beagle",
        edad: 7,
        sexo: "Macho",
        descripcion: "Perro mayor, muy sociable",
        fechaIngreso: ISODate("2026-01-15T00:00:00Z"),
        estado: "en tratamiento",
        eliminado: false,
        historialMedico: [
            { fecha: ISODate("2026-01-17T00:00:00Z"), tipo: "Revision", descripcion: "Problemas en la cadera", veterinario: "Dr. Garcia" },
            { fecha: ISODate("2026-02-03T00:00:00Z"), tipo: "Operacion", descripcion: "Cirugia de cadera", veterinario: "Dr. Garcia" },
            { fecha: ISODate("2026-03-10T00:00:00Z"), tipo: "Revision", descripcion: "Recuperacion correcta, continua con rehabilitacion", veterinario: "Dr. Garcia" }
        ]
    },
    {
        _id: 5,
        nombre: "Nala",
        especie: "Gato",
        raza: "Siames",
        edad: 1,
        sexo: "Hembra",
        descripcion: "Gatita juguetona",
        fechaIngreso: ISODate("2026-03-08T00:00:00Z"),
        estado: "disponible",
        eliminado: false,
        historialMedico: [
            { fecha: ISODate("2026-03-10T00:00:00Z"), tipo: "Vacunacion", descripcion: "Vacuna trivalente felina", veterinario: "Dra. Ruiz" }
        ]
    },
    {
        _id: 6,
        nombre: "Coco",
        especie: "Conejo",
        raza: "Enano",
        edad: 2,
        sexo: "Macho",
        descripcion: "Conejo tranquilo, acostumbrado a las personas",
        fechaIngreso: ISODate("2026-06-12T00:00:00Z"),
        estado: "adoptado",
        eliminado: false,
        historialMedico: [
            { fecha: ISODate("2026-06-14T00:00:00Z"), tipo: "Revision", descripcion: "Estado general correcto", veterinario: "Dr. Garcia" }
        ]
    }
]);

// Coleccion adoptantes: el DNI/NIE es el _id y las preferencias van embebidas
bd.adoptantes.insertMany([
    {
        _id: "12345678Z",
        nombre: "Ane",
        apellidos: "Etxeberria Lopez",
        telefono: "600111222",
        direccion: "Calle Dato 5, Vitoria-Gasteiz",
        email: "ane.etxeberria@correo.example",
        fechaRegistro: ISODate("2025-02-20T00:00:00Z"),
        preferencias: { especies: ["Perro"], edadMaxima: 6 },
        eliminado: false
    },
    {
        _id: "23456789D",
        nombre: "Jon",
        apellidos: "Martinez Ruiz",
        telefono: "600222333",
        direccion: "Avenida Gasteiz 40, Vitoria-Gasteiz",
        email: "jon.martinez@correo.example",
        fechaRegistro: ISODate("2026-11-05T00:00:00Z"),
        preferencias: { especies: ["Gato"], edadMaxima: 4 },
        eliminado: false
    },
    {
        _id: "34567890V",
        nombre: "Maite",
        apellidos: "Sanchez Perez",
        telefono: "600333444",
        direccion: "Calle Florida 8, Vitoria-Gasteiz",
        email: "maite.sanchez@correo.example",
        fechaRegistro: ISODate("2026-03-25T00:00:00Z"),
        preferencias: { especies: ["Gato", "Conejo"], edadMaxima: 3 },
        eliminado: false
    },
    {
        _id: "45678901G",
        nombre: "Unai",
        apellidos: "Garcia Fernandez",
        telefono: "600444555",
        direccion: "Calle Postas 21, Vitoria-Gasteiz",
        email: "unai.garcia@correo.example",
        fechaRegistro: ISODate("2026-06-15T00:00:00Z"),
        preferencias: { especies: ["Conejo", "Gato"], edadMaxima: 5 },
        eliminado: false
    },
    {
        _id: "56789012B",
        nombre: "Leire",
        apellidos: "Ortiz Diaz",
        telefono: "600555666",
        direccion: "Calle Herreria 3, Vitoria-Gasteiz",
        email: "leire.ortiz@correo.example",
        fechaRegistro: ISODate("2026-09-01T00:00:00Z"),
        preferencias: { especies: ["Perro", "Gato"], edadMaxima: 10 },
        eliminado: false
    }
]);

// Coleccion adopciones: referencia al animal (idAnimal) y al adoptante (dniAdoptante)
bd.adopciones.insertMany([
    {
        _id: 1,
        idAnimal: 1,
        dniAdoptante: "12345678Z",
        fechaSolicitud: ISODate("2025-03-01T00:00:00Z"),
        fechaResolucion: ISODate("2025-03-10T00:00:00Z"),
        estado: "aprobada",
        observaciones: "Vivienda con jardin, familia con experiencia",
        eliminado: false,
        seguimiento: [
            { fecha: ISODate("2025-04-10T00:00:00Z"), comentario: "Visita a domicilio: Luna se ha adaptado bien" },
            { fecha: ISODate("2025-09-15T00:00:00Z"), comentario: "Llamada de seguimiento: todo correcto" }
        ]
    },
    {
        _id: 2,
        idAnimal: 3,
        dniAdoptante: "23456789D",
        fechaSolicitud: ISODate("2026-11-10T00:00:00Z"),
        estado: "pendiente",
        observaciones: "Pendiente de visita al domicilio",
        eliminado: false,
        seguimiento: []
    },
    {
        _id: 3,
        idAnimal: 5,
        dniAdoptante: "34567890V",
        fechaSolicitud: ISODate("2026-04-02T00:00:00Z"),
        fechaResolucion: ISODate("2026-04-09T00:00:00Z"),
        estado: "rechazada",
        observaciones: "El contrato de alquiler no permite mascotas",
        eliminado: false,
        seguimiento: []
    },
    {
        _id: 4,
        idAnimal: 6,
        dniAdoptante: "45678901G",
        fechaSolicitud: ISODate("2026-06-20T00:00:00Z"),
        fechaResolucion: ISODate("2026-06-27T00:00:00Z"),
        estado: "aprobada",
        observaciones: "Adoptante con experiencia en conejos",
        eliminado: false,
        seguimiento: [
            { fecha: ISODate("2026-08-01T00:00:00Z"), comentario: "Llamada de seguimiento: Coco come bien y esta activo" }
        ]
    }
]);

// Indices que aceleran las consultas cruzadas, las comprobaciones de bajas y los listados ordenados
bd.adopciones.createIndex({ dniAdoptante: 1 });
bd.adopciones.createIndex({ idAnimal: 1 });
bd.animales.createIndex({ estado: 1 });
bd.adoptantes.createIndex({ apellidos: 1 });

print("Base de datos refugio_animales inicializada correctamente");