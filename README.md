**Colour Detection with text to speech module (MaryTTS)**

**Description**

* Loads color\_names.csv (colour names \+ RGB values) and displays pic\#.png.   
* On click, it reads the pixel's RGB and finds the nearest colour by Euclidean distance.  
* Shows the colour name in a popup and speaks it via MaryTTS.

**Setup**

* Add a marytts/ folder with the MaryTTS base files (conf, voices, etc.) and the cmu-slt-hsmm voice.  
* Add the lib/ folder with the required MaryTTS .jar dependencies.  
* Keep color\_names.csv and pic\#.png in the project root.


**Compile and run commands**  
javac \-cp "lib/\*" ColourDetection.java testMary.java  
For macOS/Linux   
java \-cp ".:lib/\*" testMary (*optional sanity check)*  
java \-cp ".:lib/\*" ColourDetection   
For Windows  
java \-cp ".;lib/\*" testMary   
java \-cp ".;lib/\*" ColourDetection

