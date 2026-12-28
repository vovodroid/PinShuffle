# PinShuffle

This Android project implements GraphenOS [PIN scrambling](https://grapheneos.org/features#pin-scrambling) feature. It runs as **Accessibility Service** and draws PIN digit keys in random way each login.
It requires Android 8 Oreo, API 26, or later.

<img height="400" alt="image" src="https://github.com/user-attachments/assets/51fbdec3-6919-4d08-a388-7c747ea7dfa5" />
&emsp;
<img  height="400" alt="image" src="https://github.com/user-attachments/assets/02aa1c76-7d4a-430f-bb34-187af3245107" /><br>
<br>
It's installed as accessibility service and some extra steps are needed to run it. Probably you also need disable Google Play Protect<br>
<br>
<details>
  <summary>Turning on</summary>

First click on <b>"Turn on"</b> button:<br>
<img width="200"  alt="image" src="https://github.com/user-attachments/assets/d9971c54-e1a5-4957-83ef-ce023fff513a" /><br>
<br>
It will take you to accessibility settings, choose something like <b>"Installed apps"</b> or <b>"Downloaded apps"</b><br>
<img width="200" alt="image" src="https://github.com/user-attachments/assets/8e24a490-c16b-4075-906e-6ccd95060d45" /><br>
<br>
In the application list find <b>"Pin Shuffle"</b>. <br>
<img width="200"  alt="image" src="https://github.com/user-attachments/assets/dcccc27d-a4e3-4ba9-ba76-da571daf63f1" /><br>
<br>
Now there are two options.<br>
If service is off, just enter turn it on:<br>

#### 1 Enable service

<img width="200" alt="image" src="https://github.com/user-attachments/assets/88e0bb6a-b14b-495d-bea2-e43b3faa8f44" /><br>
<br>
Click <b>"Allow"</b>:"</b><br>
<img width="200" alt="image" src="https://github.com/user-attachments/assets/7229424f-600f-4e78-8a65-65729191e2b4" /><br>
<br>

If settings says that <b>"Pin Shuffle is controlled by Restricted settings"</b> or it's off and grayed out perform next step:<br>
<br>

#### 2 Enable restricted settings

<details>
Click on this line, and then <b>OK</b>. Return to application.
<br>
<img width="200" alt="image" src="https://github.com/user-attachments/assets/581dad4c-b397-4551-80a9-0267d9d374bf" /><br>
<br>
Press this button, it will take you to applications list:<br>
<img width="200" alt="image" src="https://github.com/user-attachments/assets/b86bc9a1-8a9b-4079-a02e-388f9ca2a297" />


Scroll or find <b>"Pin Shuffle"</b>, enter and click on ⋮ in the top right corner:<br>
<br>
<img width="200" alt="image" src="https://github.com/user-attachments/assets/2c919019-cf9f-4189-81d1-da63978681f5" /><br>
<br>
Allow restricted settings:<br>
<img width="200" alt="image" src="https://github.com/user-attachments/assets/70e68370-3c7c-47db-8db3-993176edd83e" /><br>
<br>
You'll be prompted for PIN or fingerprint:<br>
<img width="200" alt="image" src="https://github.com/user-attachments/assets/11cd0a13-6952-4e8c-96be-0df1e979a019" />
<br><br>
Confirm your identity:<br>
<img width="200" alt="image" src="https://github.com/user-attachments/assets/5279460f-a392-4f3b-ad5b-d1a055dee427" />

Now you can return to the application and proceed with [step one](#1-enable-service)
</details>
</details>


#### Configuration

Quite simple. Turn on/off button, buttons and digits color, digits size. If there is no haptic feedback try alternative option.
After first launch button "Allow restricted settings" disappears, as it should be done only once.<br>

<img  height="400" alt="image" src="https://github.com/user-attachments/assets/02aa1c76-7d4a-430f-bb34-187af3245107" />
