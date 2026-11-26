' GymBro VBScript Launcher
' This script launches GymBro without showing a command window

Set objShell = CreateObject("WScript.Shell")
strCurrentDirectory = CreateObject("Scripting.FileSystemObject").GetParentFolderName(WScript.ScriptFullName)

' Set up paths
batFile = strCurrentDirectory & "\GymBro.bat"
jarFile = strCurrentDirectory & "\..\target\demo-0.0.1-SNAPSHOT.jar"

' Check if JAR exists
Set objFSO = CreateObject("Scripting.FileSystemObject")
If Not objFSO.FileExists(jarFile) Then
    MsgBox "Error: JAR file not found at:" & vbCrLf & jarFile & vbCrLf & vbCrLf & "Please build the project first with: mvn clean package", vbCritical, "GymBro - Build Required"
    WScript.Quit 1
End If

' Run the batch file hidden (0 = hidden, vbHide also works)
On Error Resume Next
objShell.Run batFile, 0, False

' Check if Java is available by trying to get version
Set procExec = objShell.Exec("cmd /c java -version")
If Err.Number <> 0 Then
    MsgBox "Error: Java is not installed or not in your PATH." & vbCrLf & vbCrLf & "Please install Java JDK/JRE first.", vbCritical, "GymBro - Java Required"
    WScript.Quit 1
End If

If procExec.Status <> 0 Then
    MsgBox "Error: Java could not be found." & vbCrLf & vbCrLf & "Please install Java JDK/JRE and ensure it's in your PATH.", vbCritical, "GymBro - Java Required"
    WScript.Quit 1
End If

WScript.Quit 0
