// Conferencia estatica da galeria atual; nao simula permissoes do produto.
const fs=require('node:fs'),path=require('node:path'),assert=require('node:assert/strict');
const html=fs.readFileSync(path.join(__dirname,'../prototipos.html'),'utf8');
const telas=[...html.matchAll(/<section class="screen" id="([^"]+)" data-role="([^"]+)"/g)];
const ids=new Set(telas.map(t=>t[1]));
assert.equal(telas.length,23);assert.equal(ids.size,23);
for(const a of html.matchAll(/<a data-role="([^"]+)" href="#([^"]+)"/g)){
 assert(ids.has(a[2]),'Destino inexistente: '+a[2]);
 assert(telas.some(t=>t[1]===a[2]&&t[2]===a[1]),'Papel incorreto no menu');
}
assert.equal([...html.matchAll(/src="data:image\/png;base64,/g)].length,23);
const script=html.match(/<script>([\s\S]*?)<\/script>/)[1];
new Function(script);
console.log('23 telas, imagens incorporadas, destinos e sintaxe JS conferidos. Permissoes reais sao verificadas pelos testes HTTP.');
