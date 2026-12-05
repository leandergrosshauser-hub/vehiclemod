import zlib, struct, os, json
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "src/main/resources/assets/vehiclemod")
types = {
 "city_car":("car",0xD62828),"sedan":("car",0x1D4ED8),"suv":("suv",0x2E7D32),
 "muscle_car":("sports",0x1F1F1F),"sports_car":("sports",0xFACC15),"supercar":("sports",0xFF5A00),
 "box_truck":("truck",0xC62828),"semi_truck":("truck",0x1565C0)}
def rgb(c): return ((c>>16)&255,(c>>8)&255,c&255,255)
GLASS=(142,197,232,255); DARK=(26,26,26,255); WHITE=(241,245,249,255)
def png(path, px):
    raw=b''.join(b'\x00'+b''.join(bytes(p) for p in row) for row in px)
    def ch(t,d):
        return struct.pack('>I',len(d))+t+d+struct.pack('>I',zlib.crc32(t+d)&0xffffffff)
    open(path,'wb').write(b'\x89PNG\r\n\x1a\n'+ch(b'IHDR',struct.pack('>IIBBBBB',16,16,8,6,0,0,0))+ch(b'IDAT',zlib.compress(raw))+ch(b'IEND',b''))
def rect(g,x0,y0,x1,y1,c):
    for y in range(y0,y1+1):
        for x in range(x0,x1+1): g[y][x]=c
for name,(shape,col) in types.items():
    g=[[(0,0,0,0)]*16 for _ in range(16)]; c=rgb(col)
    if shape=="car":
        rect(g,2,8,13,11,c); rect(g,5,5,10,7,GLASS)
    elif shape=="suv":
        rect(g,2,7,13,11,c); rect(g,4,3,11,6,GLASS)
    elif shape=="sports":
        rect(g,1,9,14,11,c); rect(g,5,7,10,8,GLASS); rect(g,1,7,2,8,DARK)
    else:
        rect(g,9,5,14,11,c); rect(g,12,6,14,7,GLASS); rect(g,1,3,8,11,WHITE)
    rect(g,3,12,5,14,DARK); rect(g,10,12,12,14,DARK)
    png(f"{OUT}/textures/item/{name}.png",g)
    json.dump({"parent":"minecraft:item/generated","textures":{"layer0":f"vehiclemod:item/{name}"}},open(f"{OUT}/models/item/{name}.json","w"))
