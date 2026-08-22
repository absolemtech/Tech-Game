// HISTORICO -- NO AUTORITATIVO (P4.2.5)
// Script de un solo uso, usado durante el desarrollo temprano para generar/parchear
// el curriculum de lecciones directamente en GameState.kt. El contenido real de las
// lecciones vive editado a mano en:
//   app/src/main/java/com/example/data/GameState.kt (GameCurriculum)
// NO ejecutar este script contra el GameState.kt actual -- sobreescribiria ediciones
// manuales posteriores. Se conserva solo como referencia historica de como se genero
// el contenido inicial.

const fs = require("fs");
let content = fs.readFileSync("app/src/main/java/com/example/data/GameState.kt", "utf-8");
content = content.replace(/(id = "lesson_4_hdd",\s*title = "[^"]+",\s*subtitle = "[^"]+",\s*moduleNumber = )1,/g, "$15,");
content = content.replace(/(id = "lesson_5_mobo",\s*title = "[^"]+",\s*subtitle = "[^"]+",\s*moduleNumber = )1,/g, "$16,");
content = content.replace(/(id = "lesson_6_ram",\s*title = "[^"]+",\s*subtitle = "[^"]+",\s*moduleNumber = )1,/g, "$14,");
content = content.replace(/(id = "lesson_7_ssd",\s*title = "[^"]+",\s*subtitle = "[^"]+",\s*moduleNumber = )1,/g, "$15,");
content = content.replace(/(id = "lesson_8_cooler",\s*title = "[^"]+",\s*subtitle = "[^"]+",\s*moduleNumber = )1,/g, "$17,");
content = content.replace(/(id = "lesson_9_nvme",\s*title = "[^"]+",\s*subtitle = "[^"]+",\s*moduleNumber = )1,/g, "$15,");
content = content.replace(/(id = "lesson_10_case",\s*title = "[^"]+",\s*subtitle = "[^"]+",\s*moduleNumber = )1,/g, "$18,");
fs.writeFileSync("app/src/main/java/com/example/data/GameState.kt", content);
console.log("Done");
