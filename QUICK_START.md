# 🚀 INICIO RÁPIDO

## ⚡ EN 3 PASOS:

### 1. Crear contenedor (si no existe)
```powershell
docker run -d --name mongo -p 27017:27017 mongo:7.0
```

### 2. Ejecutar aplicación
```powershell
cd C:\Users\samue\IdeaProjects\ProyectoZara_SmartPadel
.\gradlew.bat bootRun
```

### 3. Verificar en MongoDB Compass
- Host: `localhost`
- Puerto: `27017`
- BD: `zara`
- Colección: `prices`
- Verás 4 documentos ✅

---

## ¿QUÉ SUCEDE AUTOMÁTICAMENTE?

✅ Docker inicia el contenedor "mongo"  
✅ App conecta a MongoDB  
✅ Se insertan 4 registros de precios  
✅ API lista en `http://localhost:8080`  

---

## APAGAR
```
Ctrl + C
```
✅ Docker detiene automáticamente

---

## PRÓXIMA VEZ
Solo ejecuta:
```powershell
.\gradlew.bat bootRun
```
¡Los datos persisten!

