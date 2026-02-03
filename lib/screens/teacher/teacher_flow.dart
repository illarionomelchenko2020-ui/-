import 'package:flutter/material.dart';
import 'dart:math';
import '../../data/school_data.dart';
import '../../utils/alerts.dart';
import '../common/profile_screen.dart';
import '../auth/login_flow.dart';

class TeacherDashboard extends StatelessWidget {
  final String fio;
  const TeacherDashboard({super.key, required this.fio});
  
  @override 
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text("Учитель")), 
    body: Padding(
      padding: const EdgeInsets.all(30), 
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center, 
        children: [
          SizedBox(width: double.infinity, child: ElevatedButton(
            onPressed: () => Navigator.push(context, MaterialPageRoute(builder: (_) => ProfileScreen(userLog: fio, role: 'Учитель'))), 
            child: const Text("МОИ ДАННЫЕ")
          )), 
          const SizedBox(height: 20), 
          SizedBox(width: double.infinity, child: ElevatedButton(
            onPressed: () { 
              String code = (Random().nextInt(9000) + 1000).toString(); 
              SchoolData.codeToTeacher[code] = fio; 
              showAlert(context, "Код для родителя:\n\n$code"); 
            }, 
            child: const Text("ПОЛУЧИТЬ КОД")
          )),
          const SizedBox(height: 20), 
          SizedBox(width: double.infinity, child: ElevatedButton(
            onPressed: () => Navigator.push(context, MaterialPageRoute(builder: (_) => TeacherInboxScreen(teacherFio: fio))), 
            child: const Text("ЖУРНАЛ ЗАЯВЛЕНИЙ")
          )), 
          const SizedBox(height: 20), 
          TextButton(
            onPressed: () => Navigator.pushReplacement(context, MaterialPageRoute(builder: (_) => const LoginScreen())), 
            child: const Text("ВЫХОД", style: TextStyle(color: Colors.yellow))
          )
        ]
      )
    )
  );
}

class TeacherInboxScreen extends StatefulWidget {
  final String teacherFio;
  const TeacherInboxScreen({super.key, required this.teacherFio});
  @override State<TeacherInboxScreen> createState() => _TeacherInboxScreenState();
}

class _TeacherInboxScreenState extends State<TeacherInboxScreen> {
  @override
  Widget build(BuildContext context) {
    // Безопасное получение списка
    final List<Map<String, dynamic>> list = SchoolData.teacherInbox[widget.teacherFio] ?? [];
    
    return Scaffold(
      appBar: AppBar(title: const Text("Журнал заявлений")),
      body: list.isEmpty ? const Center(child: Text("Заявок нет", style: TextStyle(color: Colors.white))) : ListView.builder(
        padding: const EdgeInsets.all(20),
        itemCount: list.length,
        itemBuilder: (c, i) {
          final item = list[i];
          return Container(
            margin: const EdgeInsets.only(bottom: 25),
            padding: const EdgeInsets.all(25),
            decoration: BoxDecoration(
              color: const Color(0xFF1E1E1E),
              borderRadius: BorderRadius.circular(30),
              border: Border.all(color: Colors.white10),
            ),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                _infoRow("РОДИТЕЛЬ", item['parent'] ?? "Неизвестно"),
                const SizedBox(height: 10),
                _infoRow("РЕБЕНОК", item['child'] ?? "Неизвестно"),
                const Divider(color: Colors.yellow, height: 30),
                Row(mainAxisAlignment: MainAxisAlignment.spaceBetween, children: [
                  _infoRow("ДАТА", item['date'] ?? ""),
                  _infoRow("ВЫХОД", item['exit'] ?? ""),
                  _infoRow("ВХОД", item['entry'] ?? ""),
                ]),
                const SizedBox(height: 25),
                SizedBox(
                  width: double.infinity,
                  child: ElevatedButton(
                    onPressed: () {
                      var profile = SchoolData.userProfiles[widget.teacherFio];
                      String school = profile?['school'] ?? "";
                      String campus = profile?['campus'] ?? "";
if (school.isEmpty || campus.isEmpty) {
                        showAlert(context, "Внимание!\nЗаполните 'Школу' и 'Корпус' в профиле.");
                        return;
                      }

                      String routeKey = "${school}_$campus";

                      setState(() {
                        // Явное приведение типов для исправления ошибки
                        SchoolData.guardInbox.putIfAbsent(routeKey, () => []).add(Map<String, dynamic>.from(item));
                        SchoolData.teacherInbox[widget.teacherFio]!.removeAt(i);
                      });
                      showAlert(context, "Отправлено на охрану:\nШкола $school, $campus");
                    },
                    child: const Text("ОТПРАВИТЬ НА ОХРАНУ"),
                  ),
                ),
              ],
            ),
          );
        },
      ),
    );
  }

  Widget _infoRow(String label, String value) {
    return Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
      Text(label, style: const TextStyle(color: Colors.yellow, fontSize: 10, fontWeight: FontWeight.bold)),
      const SizedBox(height: 4),
      Text(value, style: const TextStyle(fontSize: 15, fontWeight: FontWeight.w500, color: Colors.white)),
    ]);
  }
}