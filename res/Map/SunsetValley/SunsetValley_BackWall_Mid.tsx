<?xml version="1.0" encoding="UTF-8"?>
<tileset version="1.10" tiledversion="1.12.2" name="SunsetValley_BackWall_Mid" tilewidth="32" tileheight="32" tilecount="256" columns="16">
 <image source="SunsetValley_BackWall_Mid.png" width="512" height="512"/>
 
 <!-- Giảm xác suất các ô biến thể đặc biệt (lỗ thủng, vách đá khuyết sâu) để map tự nhiên hơn -->
 <tile id="4" probability="0.4"/>
 <tile id="5" probability="0.4"/>
 <tile id="12" probability="0.25"/>
 <tile id="13" probability="0.25"/>
 <tile id="20" probability="0.4"/>
 <tile id="21" probability="0.4"/>
 <tile id="28" probability="0.25"/>
 <tile id="29" probability="0.25"/>
 <tile id="91" probability="0.15"/>
 <tile id="108" probability="0.15"/>
 <tile id="111" probability="0.25"/>
 <tile id="123" probability="0.15"/>
 <tile id="154" probability="0.3"/>
 <tile id="180" probability="0.25"/>
 <tile id="184" probability="0.25"/>

 <wangsets>
  <wangset name="Ground" type="corner" tile="-1">
   <wangcolor name="Dat" color="#ff0000" tile="17" probability="1"/>
   
   <!-- 1. Góc ngoài Trên-Trái (BR=1) -->
   <wangtile tileid="0" wangid="0,0,0,1,0,0,0,0"/>
   <wangtile tileid="4" wangid="0,0,0,1,0,0,0,0"/>
   <wangtile tileid="12" wangid="0,0,0,1,0,0,0,0"/>
   <wangtile tileid="86" wangid="0,0,0,1,0,0,0,0"/>

   <!-- 2. Cạnh cỏ Trên (BR=1, BL=1) -->
   <wangtile tileid="1" wangid="0,0,0,1,0,1,0,0"/>
   <wangtile tileid="59" wangid="0,0,0,1,0,1,0,0"/>
   <wangtile tileid="60" wangid="0,0,0,1,0,1,0,0"/>
   <wangtile tileid="61" wangid="0,0,0,1,0,1,0,0"/>
   <wangtile tileid="87" wangid="0,0,0,1,0,1,0,0"/>
   <wangtile tileid="94" wangid="0,0,0,1,0,1,0,0"/>
   <wangtile tileid="97" wangid="0,0,0,1,0,1,0,0"/>
   <wangtile tileid="121" wangid="0,0,0,1,0,1,0,0"/>
   <wangtile tileid="149" wangid="0,0,0,1,0,1,0,0"/>
   <wangtile tileid="151" wangid="0,0,0,1,0,1,0,0"/>
   <wangtile tileid="222" wangid="0,0,0,1,0,1,0,0"/>

   <!-- 3. Góc ngoài Trên-Phải (BL=1) -->
   <wangtile tileid="2" wangid="0,0,0,0,0,1,0,0"/>
   <wangtile tileid="5" wangid="0,0,0,0,0,1,0,0"/>
   <wangtile tileid="13" wangid="0,0,0,0,0,1,0,0"/>
   <wangtile tileid="63" wangid="0,0,0,0,0,1,0,0"/>
   <wangtile tileid="223" wangid="0,0,0,0,0,1,0,0"/>

   <!-- 4. Cạnh vách Trái (TR=1, BR=1) -->
   <wangtile tileid="16" wangid="0,1,0,1,0,0,0,0"/>
   <wangtile tileid="74" wangid="0,1,0,1,0,0,0,0"/>
   <wangtile tileid="82" wangid="0,1,0,1,0,0,0,0"/>
   <wangtile tileid="102" wangid="0,1,0,1,0,0,0,0"/>
   <wangtile tileid="106" wangid="0,1,0,1,0,0,0,0"/>
   <wangtile tileid="136" wangid="0,1,0,1,0,0,0,0"/>
   <wangtile tileid="164" wangid="0,1,0,1,0,0,0,0"/>
   <wangtile tileid="180" wangid="0,1,0,1,0,0,0,0"/>
   <wangtile tileid="196" wangid="0,1,0,1,0,0,0,0"/>
   <wangtile tileid="230" wangid="0,1,0,1,0,0,0,0"/>
   <wangtile tileid="237" wangid="0,1,0,1,0,0,0,0"/>

   <!-- 5. Ruột đất Giữa (TR=1, BR=1, BL=1, TL=1) -->
   <wangtile tileid="17" wangid="0,1,0,1,0,1,0,1"/>
   <wangtile tileid="75" wangid="0,1,0,1,0,1,0,1"/>
   <wangtile tileid="76" wangid="0,1,0,1,0,1,0,1"/>
   <wangtile tileid="91" wangid="0,1,0,1,0,1,0,1"/>
   <wangtile tileid="103" wangid="0,1,0,1,0,1,0,1"/>
   <wangtile tileid="107" wangid="0,1,0,1,0,1,0,1"/>
   <wangtile tileid="108" wangid="0,1,0,1,0,1,0,1"/>
   <wangtile tileid="123" wangid="0,1,0,1,0,1,0,1"/>
   <wangtile tileid="238" wangid="0,1,0,1,0,1,0,1"/>

   <!-- 6. Cạnh vách Phải (BL=1, TL=1) -->
   <wangtile tileid="18" wangid="0,0,0,0,0,1,0,1"/>
   <wangtile tileid="77" wangid="0,0,0,0,0,1,0,1"/>
   <wangtile tileid="80" wangid="0,0,0,0,0,1,0,1"/>
   <wangtile tileid="95" wangid="0,0,0,0,0,1,0,1"/>
   <wangtile tileid="104" wangid="0,0,0,0,0,1,0,1"/>
   <wangtile tileid="111" wangid="0,0,0,0,0,1,0,1"/>
   <wangtile tileid="127" wangid="0,0,0,0,0,1,0,1"/>
   <wangtile tileid="141" wangid="0,0,0,0,0,1,0,1"/>
   <wangtile tileid="168" wangid="0,0,0,0,0,1,0,1"/>
   <wangtile tileid="184" wangid="0,0,0,0,0,1,0,1"/>
   <wangtile tileid="200" wangid="0,0,0,0,0,1,0,1"/>
   <wangtile tileid="232" wangid="0,0,0,0,0,1,0,1"/>
   <wangtile tileid="239" wangid="0,0,0,0,0,1,0,1"/>

   <!-- 7. Góc ngoài Dưới-Trái (TR=1) -->
   <wangtile tileid="20" wangid="0,1,0,0,0,0,0,0"/>
   <wangtile tileid="28" wangid="0,1,0,0,0,0,0,0"/>
   <wangtile tileid="32" wangid="0,1,0,0,0,0,0,0"/>
   <wangtile tileid="244" wangid="0,1,0,0,0,0,0,0"/>
   <wangtile tileid="253" wangid="0,1,0,0,0,0,0,0"/>

   <!-- 8. Cạnh đáy Dưới (TR=1, TL=1) -->
   <wangtile tileid="33" wangid="0,1,0,0,0,0,0,1"/>
   <wangtile tileid="65" wangid="0,1,0,0,0,0,0,1"/>
   <wangtile tileid="119" wangid="0,1,0,0,0,0,0,1"/>
   <wangtile tileid="126" wangid="0,1,0,0,0,0,0,1"/>
   <wangtile tileid="153" wangid="0,1,0,0,0,0,0,1"/>
   <wangtile tileid="154" wangid="0,1,0,0,0,0,0,1"/>
   <wangtile tileid="156" wangid="0,1,0,0,0,0,0,1"/>
   <wangtile tileid="213" wangid="0,1,0,0,0,0,0,1"/>
   <wangtile tileid="246" wangid="0,1,0,0,0,0,0,1"/>
   <wangtile tileid="247" wangid="0,1,0,0,0,0,0,1"/>
   <wangtile tileid="254" wangid="0,1,0,0,0,0,0,1"/>

   <!-- 9. Góc ngoài Dưới-Phải (TL=1) -->
   <wangtile tileid="21" wangid="0,0,0,0,0,0,0,1"/>
   <wangtile tileid="29" wangid="0,0,0,0,0,0,0,1"/>
   <wangtile tileid="34" wangid="0,0,0,0,0,0,0,1"/>
   <wangtile tileid="248" wangid="0,0,0,0,0,0,0,1"/>
   <wangtile tileid="255" wangid="0,0,0,0,0,0,0,1"/>

   <!-- 10. Bốn góc khuyết trong (Inner Corners) -->
   <wangtile tileid="64" wangid="0,1,0,0,0,1,0,1"/>
   <wangtile tileid="125" wangid="0,1,0,0,0,1,0,1"/>
   <wangtile tileid="66" wangid="0,1,0,1,0,0,0,1"/>
   <wangtile tileid="214" wangid="0,1,0,1,0,0,0,1"/>
   <wangtile tileid="93" wangid="0,0,0,1,0,1,0,1"/>
   <wangtile tileid="96" wangid="0,0,0,1,0,1,0,1"/>
   <wangtile tileid="98" wangid="0,1,0,1,0,1,0,0"/>
   <wangtile tileid="122" wangid="0,1,0,1,0,1,0,0"/>

   <!-- 11. Hai góc nối chéo (Saddle/Diagonal Joints) -->
   <wangtile tileid="120" wangid="0,0,0,1,0,0,0,1"/>
   <wangtile tileid="152" wangid="0,1,0,0,0,1,0,0"/>
  </wangset>
 </wangsets>
</tileset>