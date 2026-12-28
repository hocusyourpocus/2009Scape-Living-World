for each(var field in ['GAP_LOCATIONS','GAP_CROSS_LOCATIONS','LEDGE_LOCATIONS']){
 Java.from(field5(Ap5,field).get(null)).forEach(function(a){print('GAPS',field,Java.from(a).map(loc).join(' '))})
}
print('AI',bob.getLocation(),step5)
