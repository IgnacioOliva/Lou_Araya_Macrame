package com.example.lou_araya_macram.model.gestion

object MockData {

    val sampleProducts = mutableListOf(
        Product(
            id = "PROD-001",
            name = "Arco Nupcial Macramé Elegance",
            category = ProductCategory.MATRIMONIOS,
            dimensions = "220 cm x 180 cm",
            material = "Cordón de Algodón Orgánico 5mm",
            price = 185000.0,
            status = ProductStatus.ACTIVO,
            description = "Estructura ornamental ideal para ceremonias de boda al aire libre o salones. Diseño bohemio con nudos festón y flecos densos.",
            availableStock = 2
        ),
        Product(
            id = "PROD-002",
            name = "Tapiz Pared XL Hojas Silvestres",
            category = ProductCategory.INTERIORES,
            dimensions = "150 cm x 100 cm",
            material = "Algodón Peinado y Madera de Pichilemu",
            price = 95000.0,
            status = ProductStatus.ACTIVO,
            description = "Tapiz de pared tejido a mano con soporte de rama de madera tratada. Aporta calidez y estilo artesanal a salas y dormitorios.",
            availableStock = 4
        ),
        Product(
            id = "PROD-003",
            name = "Escenografía Modular Festival Boho",
            category = ProductCategory.FESTIVALES,
            dimensions = "300 cm x 250 cm",
            material = "Cuerda Reforzada Poliéster y Algodón",
            price = 320000.0,
            status = ProductStatus.A_PEDIDO,
            description = "Telón de gran formato para escenarios, fotocalls y zonas VIP en festivales o eventos culturales.",
            availableStock = 0
        ),
        Product(
            id = "PROD-004",
            name = "Lámpara Colgante Manta Macramé",
            category = ProductCategory.INTERIORES,
            dimensions = "45 cm x 80 cm",
            material = "Hilo de Yute Natural y Algodón Cream",
            price = 62000.0,
            status = ProductStatus.ACTIVO,
            description = "Pantalla para lámpara de techo con tramas caladas que filtran luz cálida y acogedora.",
            availableStock = 5
        ),
        Product(
            id = "PROD-005",
            name = "Camino de Mesa Festivo Boda",
            category = ProductCategory.MATRIMONIOS,
            dimensions = "250 cm x 40 cm",
            material = "Cordón Fino Algodón 3mm",
            price = 45000.0,
            status = ProductStatus.ACTIVO,
            description = "Detalle elegante para mesas de banquete, integración de nudos plano y alondra.",
            availableStock = 8
        ),
        Product(
            id = "PROD-006",
            name = "Sillón Colgante Artesanal Vintage",
            category = ProductCategory.MUEBLES_ESPECIALES,
            dimensions = "110 cm x 90 cm x 120 cm",
            material = "Estructura Acero e Hilo Náutico Macramé",
            price = 210000.0,
            status = ProductStatus.INACTIVO,
            description = "Asiento suspendido de alta resistencia para terrazas y salones.",
            availableStock = 0
        )
    )

    val sampleCampaigns = mutableListOf(
        CollectionCampaign(
            id = "CAMP-001",
            title = "Colección Matrimonios Primavera 2026",
            description = "Piezas exclusivas para bodas de campo, playa y salones bohemios. Arcos, caminos de mesa y recuerdos tejidos.",
            category = ProductCategory.MATRIMONIOS,
            startDate = "01/10/2025",
            endDate = "30/11/2025",
            status = CampaignStatus.PUBLICADA,
            associatedProductIds = listOf("PROD-001", "PROD-005"),
            promoPushMessage = "¡Descubre la nueva colección de arcos y detalles para tu matrimonio soñado!",
            pushSentCount = 142
        ),
        CollectionCampaign(
            id = "CAMP-002",
            title = "Campaña Festivales & Encomiendas Culturales",
            description = "Estructuras a gran escala y montaje de fotocalls textiles para producciones de eventos masivos.",
            category = ProductCategory.FESTIVALES,
            startDate = "15/11/2025",
            endDate = "15/01/2026",
            status = CampaignStatus.PUBLICADA,
            associatedProductIds = listOf("PROD-003"),
            promoPushMessage = "Lleva la magia del macramé a tu escenario o festival con diseños gigantes.",
            pushSentCount = 89
        ),
        CollectionCampaign(
            id = "CAMP-003",
            title = "Línea Hogar & Calidez de Otoño",
            description = "Tapices de pared, mantas textiles y lámparas artesanales en tonos tierra y beige.",
            category = ProductCategory.INTERIORES,
            startDate = "01/03/2026",
            endDate = "30/04/2026",
            status = CampaignStatus.BORRADOR,
            associatedProductIds = listOf("PROD-002", "PROD-004"),
            promoPushMessage = "Renueva tus ambientes con la calidez del macramé hecho a mano.",
            pushSentCount = 0
        )
    )

    val sampleRequests = mutableListOf(
        CustomRequest(
            id = "REQ-101",
            clientName = "María Paz Silva",
            clientAlias = "MariPaz_MacrameLove",
            eventType = "Matrimonio al Aire Libre",
            dimensions = "240 cm x 200 cm",
            material = "Algodón Blanco Marfil 5mm",
            preferredColors = "Marfil y toques Palo Rosa",
            requiredDate = "12/12/2025",
            observations = "Requiero arco con soporte de madera para boda en Pirque. Incluir velo posterior.",
            status = RequestStatus.EN_COTIZACION,
            estimatedBudget = 195000.0,
            adminNotes = "Presupuesto enviado. Pendiente confirmación de abono del 50% por parte del cliente.",
            createdAt = "10/10/2025"
        ),
        CustomRequest(
            id = "REQ-102",
            clientName = "Gonzalo Morales",
            clientAlias = "GonzaloM_Events",
            eventType = "Festival de Música Folk",
            dimensions = "400 cm x 300 cm",
            material = "Cordón Náutico Ocre y Terracota",
            preferredColors = "Terracota, Yute y Mostaza",
            requiredDate = "20/01/2026",
            observations = "Telón de fondo para escenario secundario. Debe ser resistente al viento.",
            status = RequestStatus.PENDIENTE,
            estimatedBudget = null,
            adminNotes = "Revisar factibilidad técnica del montaje estructural antes de cotizar.",
            createdAt = "14/10/2025"
        ),
        CustomRequest(
            id = "REQ-103",
            clientName = "Carolina Fuentes",
            clientAlias = "CaroFuentes_Home",
            eventType = "Decoración Residencia Particular",
            dimensions = "120 cm x 80 cm",
            material = "Algodón Crudo y Mostaza",
            preferredColors = "Crudo, Mostaza y Verde Olivo",
            requiredDate = "05/11/2025",
            observations = "Tapiz para cabecero de cama King Size.",
            status = RequestStatus.APROBADA,
            estimatedBudget = 88000.0,
            adminNotes = "Abono recibido. Materiales en proceso de teñido artesanal.",
            createdAt = "02/10/2025"
        ),
        CustomRequest(
            id = "REQ-104",
            clientName = "Valeria Ríos",
            clientAlias = "ValeRios",
            eventType = "Showroom Moda Sustentable",
            dimensions = "180 cm x 50 cm",
            material = "Hilo de Yute 4mm",
            preferredColors = "Yute Natural",
            requiredDate = "28/09/2025",
            observations = "3 Caminos de mesa para exposición de prendas.",
            status = RequestStatus.COMPLETADA,
            estimatedBudget = 110000.0,
            adminNotes = "Entregado satisfactoriamente en Showroom Providencia.",
            createdAt = "20/09/2025"
        )
    )

    val sampleNotifications = mutableListOf(
        NotificationItem(
            id = "NOT-001",
            title = "¡Nueva Colección Matrimonios Primavera!",
            message = "Conoce las piezas exclusivas de macramé para bodas y eventos al aire libre. Ya disponible en el catálogo.",
            type = NotificationType.PROMOCION,
            timestamp = "Hace 2 horas",
            isRead = false,
            targetRole = UserRole.CLIENTE,
            relatedEntityId = "CAMP-001"
        ),
        NotificationItem(
            id = "NOT-002",
            title = "Nueva Solicitud de Cotización Ingresada",
            message = "Gonzalo Morales ha solicitado cotización para 'Festival de Música Folk' (REQ-102).",
            type = NotificationType.SOLICITUD,
            timestamp = "Hace 5 horas",
            isRead = false,
            targetRole = UserRole.ADMINISTRADOR,
            relatedEntityId = "REQ-102"
        ),
        NotificationItem(
            id = "NOT-003",
            title = "Actualización de Cotización REQ-101",
            message = "Tu solicitud 'Matrimonio al Aire Libre' tiene una propuesta de presupuesto disponible.",
            type = NotificationType.SOLICITUD,
            timestamp = "Ayer, 18:30",
            isRead = true,
            targetRole = UserRole.CLIENTE,
            relatedEntityId = "REQ-101"
        ),
        NotificationItem(
            id = "NOT-004",
            title = "Próximo Showroom en Parque Araucano",
            message = "Estaremos exponiendo nuestras piezas este fin de semana. ¡Escanéa códigos QR en el stand para sorpresas!",
            type = NotificationType.EVENTO,
            timestamp = "Hace 2 días",
            isRead = true,
            targetRole = UserRole.CLIENTE
        )
    )

    val defaultAdminProfile = UserProfile(
        id = "USR-ADMIN",
        name = "Lou Araya",
        alias = "LouAraya_Admin",
        email = "contacto@louarayamacrame.cl",
        phone = "+56 9 8765 4321",
        avatarUrl = "",
        role = UserRole.ADMINISTRADOR,
        pushEnabled = true,
        darkThemeEnabled = false,
        cameraPermissionGranted = true,
        locationPermissionGranted = true,
        catalogCurrency = "CLP ($)"
    )

    val defaultClientProfile = UserProfile(
        id = "USR-CLIENT-01",
        name = "María Paz Silva",
        alias = "MariPaz_MacrameLove",
        email = "maripaz.silva@email.com",
        phone = "+56 9 1234 5678",
        avatarUrl = "",
        role = UserRole.CLIENTE,
        pushEnabled = true,
        darkThemeEnabled = false,
        cameraPermissionGranted = true,
        locationPermissionGranted = true,
        catalogCurrency = "CLP ($)"
    )
}
