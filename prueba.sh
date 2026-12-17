# Instala la app en un emulador Android y saca capturas
mkdir -p salida; N=0
foto() { sleep 2; adb exec-out screencap -p > "salida/$1.png"; }
adb install -r Pastas.apk
adb root; sleep 5; adb wait-for-device
adb shell pm grant cl.pastas.widget android.permission.POST_NOTIFICATIONS
adb logcat -c
adb shell am start -W -n cl.pastas.widget/.MainActivity; sleep 5
foto 01-app
python3 tocar.py "sellar hoy"; foto 02-sellada
python3 tocar.py "agregar el widget"; foto 03-agregar
python3 tocar.py "add( to home screen| automatically)?"
adb shell input keyevent HOME; foto 04-inicio
python3 tocar.py "deshacer"; foto 05-deshecho
python3 tocar.py "sellar hoy"; foto 06-sellado-en-widget
adb shell am start -W -n cl.pastas.widget/.MainActivity; sleep 2
python3 tocar.py "deshacer"
python3 tocar.py "poner recordatorio"; foto 07-hora
python3 tocar.py "ok"; foto 08-recordatorio
adb shell dumpsys alarm | grep -A4 "cl.pastas" | head -60 > salida/alarmas.txt
adb shell settings put global auto_time 0
adb shell cmd alarm set-time $(( ($(date +%s) / 86400 * 86400 + 86400 + 19 * 3600 + 3595) * 1000 )); sleep 12
adb shell cmd statusbar expand-notifications; foto 09-notificacion
python3 tocar.py "ya me las tomé"; adb shell cmd statusbar collapse; adb shell input keyevent HOME; foto 10-tras-notificacion
tam() { adb shell am force-stop cl.pastas.widget; adb shell am start -W -n cl.pastas.widget/.MainActivity --ei pruebaAncho $1 --ei pruebaAlto $2; foto "$3"; }
tam 340 370 11-grande; tam 340 170 12-mediano; tam 165 180 13-chico
adb shell cmd alarm set-time 1808395200000; sleep 4; tam 360 420 14-abril
adb shell cmd alarm set-time 1819800000000; sleep 4; tam 300 300 15-otro-mes; tam 250 150 16-mediano-minimo
adb logcat -d -s AndroidRuntime:E AppWidgetHostView:W RemoteViews:W > salida/errores.txt
true
