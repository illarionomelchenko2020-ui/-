import 'package:flutter/material.dart';
import '../../data/school_data.dart';
import '../../utils/alerts.dart';
import '../common/profile_screen.dart';
import '../auth/login_flow.dart';

class ParentDashboard extends StatelessWidget {
  final String fio;
  const ParentDashboard({super.key, required this.fio});
  @override Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text("Родитель")), 
    body: Padding(padding: const EdgeInsets.all(30), child: Column(mainAxisAlignment: MainAxisAlignment.center, children: [
      SizedBox(width: double.infinity, child: ElevatedButton(
        onPressed: () => Navigator.push(context, MaterialPageRoute(builder: (_) => ProfileScreen(userLog: fio, role: 'Родитель'))), 
        child: const Text("МОИ ДАННЫЕ")
      )), 
      const SizedBox(height: 20), 
      SizedBox(width: double.infinity, child: ElevatedButton(
        onPressed: () => Navigator.push(context, MaterialPageRoute(builder: (_) => SendApplicationScreen(parentFio: fio))), 
        child: const Text("ОТПРАВИТЬ ЗАЯВЛЕНИЕ")
      )), 
      const SizedBox(height: 20), 
      TextButton(
        onPressed: () => Navigator.pushReplacement(context, MaterialPageRoute(builder: (_) => const LoginScreen())), 
        child: const Text("ВЫХОД", style: TextStyle(color: Colors.yellow))
      )
    ]))
  );
}

class SendApplicationScreen extends StatefulWidget {
  final String parentFio;
  const SendApplicationScreen({super.key, required this.parentFio});
  @override State<SendApplicationScreen> createState() => _SendApplicationScreenState();
}

class _SendApplicationScreenState extends State<SendApplicationScreen> {
  final _date = TextEditingController(), _exit = TextEditingController(), _entry = TextEditingController();
  bool _isFullDay = false;

  void _send() {
    String? teacherName = SchoolData.parentToTeacherLink[widget.parentFio];
    if (teacherName == null) { showAlert(context, "Ошибка: Учитель не найден"); return; }
    var profile = SchoolData.userProfiles[widget.parentFio];
    SchoolData.teacherInbox.putIfAbsent(teacherName, () => []).add({
      'parent': widget.parentFio,
      'child': profile?['fioC'] ?? "Не указано",
      'date': _date.text,
      'exit': _exit.text,
      'entry': _isFullDay ? "Отпустить до конца дня" : _entry.text,
    });
    Navigator.pop(context);
    showAlert(context, "Заявление отправлено");
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text("Новое заявление")),
      body: Padding(padding: const EdgeInsets.all(30), child: Column(mainAxisAlignment: MainAxisAlignment.center, children: [
        TextField(controller: _date, decoration: const InputDecoration(labelText: "Дата (дд.мм)")),
        const SizedBox(height: 15),
        TextField(controller: _exit, decoration: const InputDecoration(labelText: "Время выхода")),
        const SizedBox(height: 15),
        TextField(
          controller: _entry, enabled: !_isFullDay, 
          decoration: InputDecoration(labelText: "Время входа", fillColor: _isFullDay ? Colors.white10 : const Color(0xFF1E1E1E))
        ),
        const SizedBox(height: 20),
        Row(mainAxisAlignment: MainAxisAlignment.center, children: [
          Checkbox(
            value: _isFullDay, activeColor: Colors.yellow, 
            onChanged: (v) { setState(() { _isFullDay = v!; if (_isFullDay) _entry.text = "До конца дня"; else _entry.clear(); }); }
          ), 
          const Text("Отпустить до конца дня", style: TextStyle(color: Colors.white))
        ]),
        const SizedBox(height: 40),
        SizedBox(width: 250, child: ElevatedButton(onPressed: _send, child: const Text("ОТПРАВИТЬ"))),
        const SizedBox(height: 15),
        SizedBox(width: 250, child: ElevatedButton(
          style: ElevatedButton.styleFrom(backgroundColor: Colors.white10), 
          onPressed: () => Navigator.pop(context), 
          child: const Text("ОТМЕНА", style: TextStyle(color: Colors.white))
        )),
      ])),
    );
  }
}