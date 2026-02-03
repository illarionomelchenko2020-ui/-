import 'package:flutter/material.dart';
import '.W:\Проект\Проект\project1\lib\utils\alerts.dart';
import '../../utils/alerts.dart';
import '../common/profile_screen.dart';
import '../auth/login_flow.dart';

class GuardDashboard extends StatelessWidget {
  final String fio;
  const GuardDashboard({super.key, required this.fio});
  @override Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text("Охрана")),
    body: Padding(padding: const EdgeInsets.all(30), child: Column(mainAxisAlignment: MainAxisAlignment.center, children: [
      SizedBox(width: double.infinity, child: ElevatedButton(
        onPressed: () => Navigator.push(context, MaterialPageRoute(builder: (_) => ProfileScreen(userLog: fio, role: 'Охрана'))), 
        child: const Text("МОИ ДАННЫЕ")
      )),
      const SizedBox(height: 20),
      SizedBox(width: double.infinity, child: ElevatedButton(
        onPressed: () => Navigator.push(context, MaterialPageRoute(builder: (_) => GuardInboxScreen(guardFio: fio))), 
        child: const Text("СПИСОК НА ВЫХОД")
      )),
      const SizedBox(height: 20),
      TextButton(
        onPressed: () => Navigator.pushReplacement(context, MaterialPageRoute(builder: (_) => const LoginScreen())), 
        child: const Text("ВЫХОД", style: TextStyle(color: Colors.yellow))
      )
    ])),
  );
}

class GuardInboxScreen extends StatelessWidget {
  final String guardFio;
  const GuardInboxScreen({super.key, required this.guardFio});

  @override Widget build(BuildContext context) {
    var profile = SchoolData.userProfiles[guardFio];
    String school = profile?['school'] ?? "";
    String campus = profile?['campus'] ?? "";
    String routeKey = "${school}_$campus";
    
    List list = [];
    if (school.isNotEmpty && campus.isNotEmpty) {
      list = SchoolData.guardInbox[routeKey] ?? [];
    }

    return Scaffold(
      appBar: AppBar(title: Text(school.isEmpty ? "Ошибка доступа" : "Пост: $school / $campus")),
      body: (school.isEmpty || campus.isEmpty) 
      ? const Center(child: Padding(padding: EdgeInsets.all(30), child: Text("Заполните 'Школу' и 'Корпус' в своем профиле, чтобы видеть списки.", textAlign: TextAlign.center, style: TextStyle(color: Colors.yellow))))
      : list.isEmpty 
          ? const Center(child: Text("Список пуст", style: TextStyle(color: Colors.white))) 
          : ListView.builder(
              padding: const EdgeInsets.all(20),
              itemCount: list.length,
              itemBuilder: (c, i) {
                final item = list[i];
                return Container(
                  margin: const EdgeInsets.only(bottom: 15),
                  decoration: BoxDecoration(color: const Color(0xFF1E1E1E), borderRadius: BorderRadius.circular(30)),
                  child: ListTile(
                    contentPadding: const EdgeInsets.all(20),
                    title: Text(item['child'], style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 18, color: Colors.white)),
                    subtitle: Text("Выход: ${item['exit']}  |  Вход: ${item['entry']}\nРодитель: ${item['parent']}", style: const TextStyle(color: Colors.grey)),
                    trailing: const Icon(Icons.verified, color: Colors.green, size: 30),
                  ),
                );
              },
            ),
    );
  }
}