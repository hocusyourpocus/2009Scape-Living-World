change(' var b=v.b,season=(v.i+v.w.tasks)%4,l=spot(trees5[season]),g=gates21[season]',""" var b=v.b
 if(v.gardenTask21!==v.w.tasks){
  v.gardenTask21=v.w.tasks
  var n=(v.i+v.w.tasks)%4
  // The east maze has an isolated pocket around its tree in this map.
  // Use that garden only if a player can reach a harvest tile from the gate.
  if(n===1&&!walk21.path(new L(2921,5473,0),new L(2930,5463,0))&&!walk21.path(new L(2921,5473,0),new L(2931,5462,0)))n=(v.i+floor(v.w.tasks/4))%2?0:3
  v.season21=n
 }
 var season=v.season21,l=spot(trees5[season]),g=gates21[season]""")

