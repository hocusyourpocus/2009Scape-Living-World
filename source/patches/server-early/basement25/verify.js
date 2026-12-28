var P='content.global.skill.construction.'
for each(var a in ['HouseManager','HouseRoomChecks','Room','BuildRoomDialogue','decoration.StaircasePlugin','decoration.StaircasePlugin$BuildDialogue','BuildingUtils','RemovalDialogue'])print('VERIFIED',a,Java.type(P+a).class.getDeclaredMethods().length)


