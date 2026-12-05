# Modelo relacional — CEA Ejercicio 28 (Lavadero)

Fuente: db/supabase/ddl-dml.sql. Motor destino: Supabase (PostgreSQL).

Las consultas de la Unidad 4 usan producto, categoria, servicio, proveedor y producto_proveedor.

## Tablas

### automotor
id_automotor, placa, marca, tipo, color, id_cliente

### cargo
id_cargo, codigo, nombre, funciones

### categoria
id_categoria, codigo, nombre, icono

### cliente
id_cliente, tipo_documento, numero_documento, nombres, apellidos, correo, direccion, telefono

### cola_vehiculo
id_cola, id_automotor, id_orden_venta, posicion, fecha_hora_llegada, estado

### comprobante_pago
id_comprobante, codigo_transaccion, fecha_pago, id_empresa, id_proveedor, id_pedido, informacion_pago, valor_pagado, cuenta_bancaria

### contrato
id_contrato, id_empleado, id_cargo, fecha_inicio, sueldo_base, horario, estado

### cotizacion
id_cotizacion, codigo, fecha_emision, fecha_expiracion, tiempo_entrega_dias, id_proveedor, id_empleado, estado, observacion

### cotizacion_detalle
id_detalle_cotizacion, id_cotizacion, consecutivo, id_producto, nombre, marca, descripcion, tiempo_garantia_meses, precio_unitario, descuento, iva, precio_con_iva, precio_con_iva_descuento

### cubiculo
id_cubiculo, codigo, nombre, area, estado

### empleado
id_empleado, tipo_documento, numero_documento, nombres, apellidos, fecha_nacimiento, genero, correo, direccion, telefono

### empleado_cargo
id_empleado, id_cargo

### empresa
id_empresa, nit, razon_social, direccion, telefono, correo, cuenta_bancaria

### nota_correccion
id_nota_correccion, codigo, fecha_emision, fecha_max_confirmacion, fecha_max_entrega, id_pedido, id_proveedor, id_nota_anterior

### nota_correccion_detalle
id_detalle_nota, id_nota_correccion, consecutivo, id_producto, marca, nombre, precio_unitario, iva, unidades, descuento, precio_errado, diferencia_precio, unidades_erradas, diferencia_unidades, descuento_errado, diferencia_descuento, precio_total_diferencia

### orden_venta
id_orden_venta, codigo, fecha_solicitud, id_empresa, id_cliente, id_empleado, id_automotor, tipo, total

### orden_venta_producto
id_detalle_producto, id_orden_venta, consecutivo, id_producto, marca, precio_venta, iva, unidades, valor_iva, precio_total_con_iva, descuento, precio_total_pagar

### orden_venta_servicio
id_detalle_servicio, id_orden_venta, consecutivo, id_servicio, precio_venta, iva, valor_iva, precio_total_con_iva, descuento, precio_total_pagar, descripcion_aplicada, fecha_hora_inicio, fecha_hora_fin, id_empleado, id_cubiculo

### pedido
id_pedido, codigo, id_cotizacion, fecha_recepcion, estado

### pedido_detalle
id_detalle_pedido, id_pedido, id_producto, unidades_recibidas, aceptado

### producto
id_producto, codigo, nombre, precio_venta, descripcion, imagen, estado, marca, precio_compra, stock, id_categoria

### producto_proveedor
id_producto, id_proveedor, precio_compra

### proveedor
id_proveedor, nit, razon_social, direccion, telefono, correo, informacion_pago, cuenta_bancaria

### servicio
id_servicio, codigo, nombre, precio_venta, descripcion, imagen, estado, id_categoria

## Relaciones (llaves foráneas)

- automotor.id_cliente → cliente.id_cliente
- cola_vehiculo.id_automotor → automotor.id_automotor
- cola_vehiculo.id_orden_venta → orden_venta.id_orden_venta
- comprobante_pago.id_empresa → empresa.id_empresa
- comprobante_pago.id_pedido → pedido.id_pedido
- comprobante_pago.id_proveedor → proveedor.id_proveedor
- contrato.id_cargo → cargo.id_cargo
- contrato.id_empleado → empleado.id_empleado
- cotizacion.id_empleado → empleado.id_empleado
- cotizacion.id_proveedor → proveedor.id_proveedor
- cotizacion_detalle.id_cotizacion → cotizacion.id_cotizacion
- cotizacion_detalle.id_producto → producto.id_producto
- empleado_cargo.id_cargo → cargo.id_cargo
- empleado_cargo.id_empleado → empleado.id_empleado
- nota_correccion.id_nota_anterior → nota_correccion.id_nota_correccion
- nota_correccion.id_pedido → pedido.id_pedido
- nota_correccion.id_proveedor → proveedor.id_proveedor
- nota_correccion_detalle.id_nota_correccion → nota_correccion.id_nota_correccion
- nota_correccion_detalle.id_producto → producto.id_producto
- orden_venta.id_automotor → automotor.id_automotor
- orden_venta.id_cliente → cliente.id_cliente
- orden_venta.id_empleado → empleado.id_empleado
- orden_venta.id_empresa → empresa.id_empresa
- orden_venta_producto.id_orden_venta → orden_venta.id_orden_venta
- orden_venta_producto.id_producto → producto.id_producto
- orden_venta_servicio.id_cubiculo → cubiculo.id_cubiculo
- orden_venta_servicio.id_empleado → empleado.id_empleado
- orden_venta_servicio.id_orden_venta → orden_venta.id_orden_venta
- orden_venta_servicio.id_servicio → servicio.id_servicio
- pedido.id_cotizacion → cotizacion.id_cotizacion
- pedido_detalle.id_pedido → pedido.id_pedido
- pedido_detalle.id_producto → producto.id_producto
- producto.id_categoria → categoria.id_categoria
- producto_proveedor.id_producto → producto.id_producto
- producto_proveedor.id_proveedor → proveedor.id_proveedor
- servicio.id_categoria → categoria.id_categoria