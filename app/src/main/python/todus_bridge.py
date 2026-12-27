from todus import ToDusClient2
client = None
mi_numero = ""
server_numero = "5353014198"
def conectar(numero):
    global client, mi_numero
    mi_numero = numero
    client = ToDusClient2(numero)
    client.login_with_phone_only()
    return f"✅ Conectado a ToDus como {numero} con todus-sdk"
def enviar_al_servidor(mensaje):
    global client
    if client is None:
        return "❌ No conectado"
    client.send_message(server_numero, mensaje)
    return f"📤 Enviado a {server_numero}"
def borrar_chat():
    return "🗑️ Borrando mensajes..."
