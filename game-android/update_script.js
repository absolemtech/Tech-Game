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
content = content.replace(/(id = "lesson_2_psu_\d+",\s*title = "[^"]+",\s*subtitle = "[^"]+",\s*moduleNumber = )1,/g, "$12,");
content = content.replace(/(id = "lesson_3_gpu_\d+",\s*title = "[^"]+",\s*subtitle = "[^"]+",\s*moduleNumber = )1,/g, "$13,");
content = content.replace(/(id = "lesson_mod2_\d+",\s*title = "[^"]+",\s*subtitle = "[^"]+",\s*moduleNumber = )2,/g, "$19,");
content = content.replace(/(id = "lesson_4",\s*title = "[^"]+",\s*subtitle = "[^"]+",\s*moduleNumber = )1,/g, "$15,");
content = content.replace(/(id = "lesson_5",\s*title = "[^"]+",\s*subtitle = "[^"]+",\s*moduleNumber = )1,/g, "$16,");
content = content.replace(/(id = "lesson_7",\s*title = "[^"]+",\s*subtitle = "[^"]+",\s*moduleNumber = )1,/g, "$15,");
content = content.replace(/(id = "lesson_8",\s*title = "[^"]+",\s*subtitle = "[^"]+",\s*moduleNumber = )1,/g, "$17,");
content = content.replace(/(id = "lesson_9",\s*title = "[^"]+",\s*subtitle = "[^"]+",\s*moduleNumber = )1,/g, "$15,");
content = content.replace(/(id = "lesson_10",\s*title = "[^"]+",\s*subtitle = "[^"]+",\s*moduleNumber = )1,/g, "$18,");
fs.writeFileSync("app/src/main/java/com/example/data/GameState.kt", content);
console.log("Done");
