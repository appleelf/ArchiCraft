const fs=require('fs')
const src=fs.readFileSync('Survival.java','utf8')
const take=(a,b)=>{
 const i=src.indexOf(" static "+a),j=src.indexOf(" static "+b,i+1)
 if(i<0||j<=i)throw Error(a+" -> "+b)
 return src.slice(i,j).replaceAll('Survival::','SlabTrial::')
}
const methods=[
 take('int x(','boolean valid('),
 take('boolean partial(','void placeAt('),
 take('boolean accessible(','void walk('),
 take('boolean near(','List<String> candidates'),
 take('void climb()','void descend()'),
 take('void work()','void supplyTick()'),
 take('void verify()','boolean accessible('),
 take('BlockHitResult support(','boolean equip(').replace('mc.f_91073_,mc.f_91074_,from','mc.f_91073_,null,from').replace('mc.f_91072_.m_105286_()','4.5')
].join('\n')
fs.writeFileSync('checks/SlabTrial.java',fs.readFileSync('checks/SlabTrial.in','utf8').replace('/* SOURCE */',methods))
