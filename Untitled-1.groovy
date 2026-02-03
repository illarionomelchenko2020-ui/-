import 'package:flutter/material.dart';
import 'dart:math';
import 'dart:ui';

// ==========================================
// 1. ХРАНИЛИЩЕ ДАННЫХ
// ==========================================

class SchoolData {
  static final List<PendingUser> pendingRequests = [];
  
  // Входящие учителя: Ключ - ФИО учителя
  static final Map<String, List<Map<String, dynamic>>> teacherInbox = {}; 
  
  // Входящие охраны: Ключ - "НазваниеШколы_Корпус" (например "Школа1_БлокА")
  static final Map<String, List<Map<String, dynamic>>> guardInbox = {};

  static final Map<String, String> codeToTeacher = {};
  static final Map<String, String> parentToTeacherLink = {};
  
  // Профили пользователей
  static final Map<String, Map<String, String>> userProfiles = {};

  static final Map<String, Map<String, String>> users = {
    'admin_1': {'pass': 'pass1', 'role': 'Админ'},
  };
}

class PendingUser {
  final String fio, password, role;
  PendingUser({required this.fio, required this.password, required this.role});
}

void main() => runApp(const SchoolApp());

// ==========================================
// 2. ГЛАВНЫЙ КЛАСС И СТИЛЬ
// ==========================================

class SchoolApp extends StatelessWidget {
  const SchoolApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      theme: ThemeData.dark().copyWith(
        scaffoldBackgroundColor: Colors.black,
        primaryColor: Colors.yellow,
        appBarTheme: const AppBarTheme(backgroundColor: Colors.black, centerTitle: true),
        elevatedButtonTheme: ElevatedButtonThemeData(
          style: ElevatedButton.styleFrom(
            backgroundColor: Colors.yellow,
            foregroundColor: Colors.black,
            shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(30)),
            padding: const EdgeInsets.symmetric(vertical: 18),
            textStyle: const TextStyle(fontWeight: FontWeight.bold),
          ),
        ),
        inputDecorationTheme: InputDecorationTheme(
          filled: true,
          fillColor: const Color(0xFF1E1E1E),
          enabledBorder: OutlineInputBorder(borderRadius: BorderRadius.circular(30), borderSide: const BorderSide(color: Colors.yellow)),
          disabledBorder: OutlineInputBorder(borderRadius: BorderRadius.circular(30), borderSide: const BorderSide(color: Colors.white10)),
          focusedBorder: OutlineInputBorder(borderRadius: BorderRadius.circular(30), borderSide: const BorderSide(color: Colors.yellow, width: 2)),
        ),
      ),
      home: const LoginScreen(),
    );
  }
}

// ==========================================
// 3. УВЕДОМЛЕНИЯ
// ==========================================

void showAlert(BuildContext context, String message) {
  showDialog(
    context: context,
    barrierColor: Colors.black.withOpacity(0.7),
    builder: (ctx) => BackdropFilter(
      filter: ImageFilter.blur(sigmaX: 12, sigmaY: 12),
      child: Dialog(
        backgroundColor: Colors.transparent,
        child: Container(
          padding: const EdgeInsets.all(30),
          decoration: BoxDecoration(
            color: const Color(0xFF1E1E1E).withOpacity(0.9),
            borderRadius: BorderRadius.circular(30),
            border: Border.all(color: Colors.yellow.withOpacity(0.5)),
          ),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              const Icon(Icons.info_outline, color: Colors.yellow, size: 50),
              const SizedBox(height: 20),
              Text(message, textAlign: TextAlign.center, style: const TextStyle(fontSize: 18)),
              const SizedBox(height: 30),
              SizedBox(width: double.infinity, child: ElevatedButton(onPressed: () => Navigator.pop(ctx), child: const Text("ЗАКРЫТЬ"))),
            ],
          ),
        ),
      ),
    ),
  );
}

// ==========================================
// 4. ПРОФИЛЬ (С НОВЫМИ ПОЛЯМИ)
// ==========================================

class ProfileScreen extends StatefulWidget {
  final String userLog;
  final String role;
  const ProfileScreen({super.key, required this.userLog, required this.role});
  @override State<ProfileScreen> createState() => _ProfileScreenState();
}

class _ProfileScreenState extends State<ProfileScreen> {
  bool _isEditing = false;
  
  // Контроллеры общие
  final _fio = TextEditingController(), _birth = TextEditingController();
  final _ser = TextEditingController(), _num = TextEditingController();
  
  // Контроллеры Родителя
  final _addr = TextEditingController(), _fioC = TextEditingController(), _birthC = TextEditingController();
  
  // Контроллеры Учителя и Охраны (НОВЫЕ)
  final _school = TextEditingController(), _campus = TextEditingController();

  @override
  void initState() {
    super.initState();
    var d = SchoolData.userProfiles[widget.userLog];
    _fio.text = d?['fio'] ?? widget.userLog;
    if (d != null) {
      _birth.text = d['birth'] ?? ''; _ser.text = d['ser'] ?? ''; _num.text = d['num'] ?? '';
      _addr.text = d['addr'] ?? ''; _fioC.text = d['fioC'] ?? ''; _birthC.text = d['birthC'] ?? '';
      _school.text = d['school'] ?? ''; _campus.text = d['campus'] ?? '';
    }
  }

  @override
  Widget build(BuildContext context) {
    bool hasData = SchoolData.userProfiles.containsKey(widget.userLog);
    // Проверка: нужно ли показывать поля школы (Учитель или Охрана)
    bool isStaff = (widget.role == 'Учитель' || widget.role == 'Охрана');

    return Scaffold(
      appBar: AppBar(title: const Text("Мои данные")),
      body: Stack(children: [
        SingleChildScrollView(
          padding: const EdgeInsets.symmetric(horizontal: 30, vertical: 20),
          child: Column(children: [
            _buildField("ФИО", _fio),
            const SizedBox(height: 15),
            _buildField("Дата рождения", _birth),
            const SizedBox(height: 25),
            const Center(child: Text("Паспорт", style: TextStyle(color: Colors.yellow, fontWeight: FontWeight.bold))),
            const SizedBox(height: 15),
            Row(children: [
              Expanded(child: _buildField("Серия", _ser)),
              const SizedBox(width: 15),
              Expanded(child: _buildField("Номер", _num)),
            ]),
            
            // Блок для Учителя и Охраны
            if (isStaff) ...[
              const SizedBox(height: 25),
              const Center(child: Text("Место работы", style: TextStyle(color: Colors.yellow, fontWeight: FontWeight.bold))),
              const SizedBox(height: 15),
              _buildField("Школа (№ или название)", _school),
              const SizedBox(height: 15),
              _buildField("Корпус", _campus),
            ],

            // Блок для Родителя
            if (widget.role == 'Родитель') ...[
              const SizedBox(height: 15),
              _buildField("ФИО ребенка", _fioC),
              const SizedBox(height: 15),
              _buildField("Дата рождения ребенка", _birthC),
              const SizedBox(height: 15),
              _buildField("Место проживания", _addr),
            ],

            const SizedBox(height: 40),
            
            if (!_isEditing && hasData) const SizedBox(height: 60) else
            SizedBox(width: double.infinity, child: ElevatedButton(onPressed: () {
              setState(() {
                SchoolData.userProfiles[widget.userLog] = {
                  'fio': _fio.text, 'birth': _birth.text, 'ser': _ser.text, 'num': _num.text,
                  'addr': _addr.text, 'fioC': _fioC.text, 'birthC': _birthC.text,
                  'school': _school.text, 'campus': _campus.text // Сохраняем новые поля
                };
                _isEditing = false;
              });
              showAlert(context, "Данные сохранены!");
            }, child: const Text("СОХРАНИТЬ ДАННЫЕ"))),
          ]),
        ),
        if (hasData && !_isEditing) Positioned(left: 20, bottom: 20, child: TextButton.icon(onPressed: () => setState(() => _isEditing = true), icon: const Icon(Icons.edit, size: 16, color: Colors.yellow), label: const Text("Редактировать", style: TextStyle(color: Colors.yellow))))
      ]),
    );
  }

  Widget _buildField(String label, TextEditingController ctrl) {
    if (_isEditing || !SchoolData.userProfiles.containsKey(widget.userLog)) {
      return TextField(controller: ctrl, decoration: InputDecoration(labelText: label));
    }
    return Container(
      width: double.infinity, padding: const EdgeInsets.symmetric(vertical: 12, horizontal: 15),
      decoration: BoxDecoration(color: const Color(0xFF1E1E1E), borderRadius: BorderRadius.circular(15)),
      child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
        Text(label, style: const TextStyle(color: Colors.yellow, fontSize: 10)),
        const SizedBox(height: 4),
        Text(ctrl.text.isEmpty ? "—" : ctrl.text, style: const TextStyle(fontSize: 16)),
      ]),
    );
  }
}

// ==========================================
// 5. ОТПРАВКА ЗАЯВЛЕНИЯ (РОДИТЕЛЬ)
// ==========================================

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
        TextField(controller: _entry, enabled: !_isFullDay, decoration: InputDecoration(labelText: "Время входа", fillColor: _isFullDay ? Colors.white10 : const Color(0xFF1E1E1E))),
        const SizedBox(height: 20),
        Row(mainAxisAlignment: MainAxisAlignment.center, children: [Checkbox(value: _isFullDay, activeColor: Colors.yellow, onChanged: (v) { setState(() { _isFullDay = v!; if (_isFullDay) _entry.text = "До конца дня"; else _entry.clear(); }); }), const Text("Отпустить до конца дня")]),
        const SizedBox(height: 40),
        SizedBox(width: 250, child: ElevatedButton(onPressed: _send, child: const Text("ОТПРАВИТЬ"))),
        const SizedBox(height: 15),
        SizedBox(width: 250, child: ElevatedButton(style: ElevatedButton.styleFrom(backgroundColor: Colors.white10), onPressed: () => Navigator.pop(context), child: const Text("ОТМЕНА", style: TextStyle(color: Colors.white)))),
      ])),
    );
  }
}

// ==========================================
// 6. ЖУРНАЛ УЧИТЕЛЯ (С МАРШРУТИЗАЦИЕЙ)
// ==========================================

class TeacherInboxScreen extends StatefulWidget {
  final String teacherFio;
  const TeacherInboxScreen({super.key, required this.teacherFio});
  @override State<TeacherInboxScreen> createState() => _TeacherInboxScreenState();
}

class _TeacherInboxScreenState extends State<TeacherInboxScreen> {
  @override
  Widget build(BuildContext context) {
    final list = SchoolData.teacherInbox[widget.teacherFio] ?? [];
    return Scaffold(
      appBar: AppBar(title: const Text("Журнал заявлений")),
      body: list.isEmpty ? const Center(child: Text("Заявок нет")) : ListView.builder(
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
                _infoRow("РОДИТЕЛЬ", item['parent']),
                const SizedBox(height: 10),
                _infoRow("РЕБЕНОК", item['child']),
                const Divider(color: Colors.yellow, height: 30),
                Row(mainAxisAlignment: MainAxisAlignment.spaceBetween, children: [
                  _infoRow("ДАТА", item['date']),
                  _infoRow("ВЫХОД", item['exit']),
                  _infoRow("ВХОД", item['entry']),
                ]),
                const SizedBox(height: 25),
                SizedBox(
                  width: double.infinity,
                  child: ElevatedButton(
                    onPressed: () {
                      // 1. Получаем данные учителя
                      var profile = SchoolData.userProfiles[widget.teacherFio];
                      String school = profile?['school'] ?? "";
                      String campus = profile?['campus'] ?? "";

                      // 2. Проверка заполнения
                      if (school.isEmpty || campus.isEmpty) {
                        showAlert(context, "Внимание!\nЗаполните в профиле поля 'Школа' и 'Корпус', чтобы отправить данные на нужный пост охраны.");
                        return;
                      }

                      // 3. Формируем ключ маршрута
                      String routeKey = "${school}_$campus";

                      setState(() {
                        // 4. Отправляем в конкретный ящик охраны
                        SchoolData.guardInbox.putIfAbsent(routeKey, () => []).add(item);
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
      Text(value, style: const TextStyle(fontSize: 15, fontWeight: FontWeight.w500)),
    ]);
  }
}

// ==========================================
// 7. ЖУРНАЛ ОХРАНЫ (ФИЛЬТРАЦИЯ ПО ШКОЛЕ)
// ==========================================

class GuardDashboard extends StatelessWidget {
  final String fio;
  const GuardDashboard({super.key, required this.fio});
  @override Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text("Охрана")),
    body: Padding(padding: const EdgeInsets.all(30), child: Column(mainAxisAlignment: MainAxisAlignment.center, children: [
      SizedBox(width: double.infinity, child: ElevatedButton(onPressed: () => Navigator.push(context, MaterialPageRoute(builder: (_) => ProfileScreen(userLog: fio, role: 'Охрана'))), child: const Text("МОИ ДАННЫЕ"))),
      const SizedBox(height: 20),
      SizedBox(width: double.infinity, child: ElevatedButton(onPressed: () => Navigator.push(context, MaterialPageRoute(builder: (_) => GuardInboxScreen(guardFio: fio))), child: const Text("СПИСОК НА ВЫХОД"))),
      const SizedBox(height: 20),
      TextButton(onPressed: () => Navigator.pushReplacement(context, MaterialPageRoute(builder: (_) => const LoginScreen())), child: const Text("ВЫХОД", style: TextStyle(color: Colors.yellow)))
    ])),
  );
}

class GuardInboxScreen extends StatelessWidget {
  final String guardFio;
  const GuardInboxScreen({super.key, required this.guardFio});

  @override Widget build(BuildContext context) {
    // 1. Узнаем школу и корпус охранника
    var profile = SchoolData.userProfiles[guardFio];
    String school = profile?['school'] ?? "";
    String campus = profile?['campus'] ?? "";
    String routeKey = "${school}_$campus";
    
    // 2. Получаем список только для ЭТОЙ школы
    List list = [];
    if (school.isNotEmpty && campus.isNotEmpty) {
      list = SchoolData.guardInbox[routeKey] ?? [];
    }

    return Scaffold(
      appBar: AppBar(title: Text(school.isEmpty ? "Ошибка доступа" : "Пост: $school / $campus")),
      body: (school.isEmpty || campus.isEmpty) 
      ? Center(child: Padding(padding: const EdgeInsets.all(30), child: Text("Заполните 'Школу' и 'Корпус' в своем профиле, чтобы видеть списки.", textAlign: TextAlign.center, style: TextStyle(color: Colors.yellow))))
      : list.isEmpty 
          ? const Center(child: Text("Список пуст")) 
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
                    title: Text(item['child'], style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 18)),
                    subtitle: Text("Выход: ${item['exit']}  |  Вход: ${item['entry']}\nРодитель: ${item['parent']}"),
                    trailing: const Icon(Icons.verified, color: Colors.green, size: 30),
                  ),
                );
              },
            ),
    );
  }
}

// ==========================================
// 8. ОСТАЛЬНЫЕ ЭКРАНЫ
// ==========================================

class ParentDashboard extends StatelessWidget {
  final String fio;
  const ParentDashboard({super.key, required this.fio});
  @override Widget build(BuildContext context) => Scaffold(appBar: AppBar(title: const Text("Родитель")), body: Padding(padding: const EdgeInsets.all(30), child: Column(mainAxisAlignment: MainAxisAlignment.center, children: [SizedBox(width: double.infinity, child: ElevatedButton(onPressed: () => Navigator.push(context, MaterialPageRoute(builder: (_) => ProfileScreen(userLog: fio, role: 'Родитель'))), child: const Text("МОИ ДАННЫЕ"))), const SizedBox(height: 20), SizedBox(width: double.infinity, child: ElevatedButton(onPressed: () => Navigator.push(context, MaterialPageRoute(builder: (_) => SendApplicationScreen(parentFio: fio))), child: const Text("ОТПРАВИТЬ ЗАЯВЛЕНИЕ"))), const SizedBox(height: 20), TextButton(onPressed: () => Navigator.pushReplacement(context, MaterialPageRoute(builder: (_) => const LoginScreen())), child: const Text("ВЫХОД", style: TextStyle(color: Colors.yellow)))])));
}

class TeacherDashboard extends StatelessWidget {
  final String fio;
  const TeacherDashboard({super.key, required this.fio});
  @override Widget build(BuildContext context) => Scaffold(appBar: AppBar(title: const Text("Учитель")), body: Padding(padding: const EdgeInsets.all(30), child: Column(mainAxisAlignment: MainAxisAlignment.center, children: [SizedBox(width: double.infinity, child: ElevatedButton(onPressed: () => Navigator.push(context, MaterialPageRoute(builder: (_) => ProfileScreen(userLog: fio, role: 'Учитель'))), child: const Text("МОИ ДАННЫЕ"))), const SizedBox(height: 20), SizedBox(width: double.infinity, child: ElevatedButton(onPressed: () { String code = (Random().nextInt(9000) + 1000).toString(); SchoolData.codeToTeacher[code] = fio; showAlert(context, "Одноразовый код для родителя:\n\n$code"); }, child: const Text("СОЗДАТЬ КОД ДЛЯ РОДИТЕЛЯ"))), const SizedBox(height: 20), SizedBox(width: double.infinity, child: ElevatedButton(onPressed: () => Navigator.push(context, MaterialPageRoute(builder: (_) => TeacherInboxScreen(teacherFio: fio))), child: const Text("ЖУРНАЛ ЗАЯВЛЕНИЙ"))), const SizedBox(height: 20), TextButton(onPressed: () => Navigator.pushReplacement(context, MaterialPageRoute(builder: (_) => const LoginScreen())), child: const Text("ВЫХОД", style: TextStyle(color: Colors.yellow)))])));
}

class AdminDashboard extends StatelessWidget { const AdminDashboard({super.key}); @override Widget build(BuildContext context) => Scaffold(appBar: AppBar(title: const Text("Админ")), body: Padding(padding: const EdgeInsets.all(30), child: Column(mainAxisAlignment: MainAxisAlignment.center, children: [const Icon(Icons.admin_panel_settings, size: 80, color: Colors.yellow), const SizedBox(height: 50), SizedBox(width: double.infinity, child: ElevatedButton(onPressed: () => Navigator.push(context, MaterialPageRoute(builder: (_) => const AdminPendingScreen())), child: const Text("ЗАЯВКИ НА РЕГИСТРАЦИЮ"))), const SizedBox(height: 20), TextButton(onPressed: () => Navigator.pushReplacement(context, MaterialPageRoute(builder: (_) => const LoginScreen())), child: const Text("ВЫХОД", style: TextStyle(color: Colors.yellow)))]))); }
class AdminPendingScreen extends StatefulWidget { const AdminPendingScreen({super.key}); @override State<AdminPendingScreen> createState() => _AdminPendingScreenState(); }
class _AdminPendingScreenState extends State<AdminPendingScreen> { @override Widget build(BuildContext context) => Scaffold(appBar: AppBar(title: const Text("Ожидание")), body: SchoolData.pendingRequests.isEmpty ? const Center(child: Text("Нет заявок")) : ListView.builder(padding: const EdgeInsets.all(20), itemCount: SchoolData.pendingRequests.length, itemBuilder: (c, i) => Container(margin: const EdgeInsets.only(bottom: 10), decoration: BoxDecoration(color: const Color(0xFF1E1E1E), borderRadius: BorderRadius.circular(20)), child: ListTile(title: Text(SchoolData.pendingRequests[i].fio), subtitle: Text(SchoolData.pendingRequests[i].role), trailing: IconButton(icon: const Icon(Icons.check_circle, color: Colors.green, size: 30), onPressed: () { setState(() { var r = SchoolData.pendingRequests[i]; SchoolData.users[r.fio] = {'pass': r.password, 'role': r.role}; SchoolData.pendingRequests.removeAt(i); }); }))))); }

class LoginScreen extends StatefulWidget { const LoginScreen({super.key}); @override State<LoginScreen> createState() => _LoginScreenState(); }
class _LoginScreenState extends State<LoginScreen> { final _u = TextEditingController(), _p = TextEditingController(); void _login() { final l = _u.text.trim(); if (SchoolData.users.containsKey(l) && SchoolData.users[l]!['pass'] == _p.text) { final r = SchoolData.users[l]!['role']; Widget n = (r == 'Админ') ? const AdminDashboard() : (r == 'Учитель') ? TeacherDashboard(fio: l) : (r == 'Родитель') ? ParentDashboard(fio: l) : GuardDashboard(fio: l); Navigator.pushReplacement(context, MaterialPageRoute(builder: (_) => n)); } else { showAlert(context, "Ошибка входа"); } } @override Widget build(BuildContext context) => Scaffold(body: Center(child: SingleChildScrollView(padding: const EdgeInsets.all(40), child: Column(children: [const Icon(Icons.lock_person, size: 80, color: Colors.yellow), const SizedBox(height: 40), TextField(controller: _u, decoration: const InputDecoration(labelText: "Логин")), const SizedBox(height: 15), TextField(controller: _p, obscureText: true, decoration: const InputDecoration(labelText: "Пароль")), const SizedBox(height: 30), SizedBox(width: double.infinity, child: ElevatedButton(onPressed: _login, child: const Text("ВОЙТИ"))), TextButton(onPressed: () => Navigator.push(context, MaterialPageRoute(builder: (_) => const RoleSelect())), child: const Text("РЕГИСТРАЦИЯ", style: TextStyle(color: Colors.yellow)))])))); }
class RoleSelect extends StatelessWidget { const RoleSelect({super.key}); @override Widget build(BuildContext context) => Scaffold(appBar: AppBar(title: const Text("Роль")), body: Center(child: Column(mainAxisAlignment: MainAxisAlignment.center, children: ["Родитель", "Учитель", "Охрана"].map((r) => Padding(padding: const EdgeInsets.all(10), child: SizedBox(width: 250, child: ElevatedButton(onPressed: () => Navigator.push(context, MaterialPageRoute(builder: (_) => RegForm(role: r))), child: Text(r))))).toList()))); }
class RegForm extends StatelessWidget { final String role; final _u = TextEditingController(), _p = TextEditingController(), _c = TextEditingController(); RegForm({super.key, required this.role}); @override Widget build(BuildContext context) => Scaffold(appBar: AppBar(title: Text(role)), body: Padding(padding: const EdgeInsets.all(30), child: Column(children: [TextField(controller: _u, decoration: const InputDecoration(labelText: "ФИО")), const SizedBox(height: 15), TextField(controller: _p, decoration: const InputDecoration(labelText: "Пароль")), if (role == 'Родитель') ...[const SizedBox(height: 15), TextField(controller: _c, decoration: const InputDecoration(labelText: "Код учителя"))], const Spacer(), SizedBox(width: double.infinity, child: ElevatedButton(onPressed: () { final f = _u.text.trim(); if (role == 'Родитель') { if (SchoolData.codeToTeacher.containsKey(_c.text)) { SchoolData.users[f] = {'pass': _p.text, 'role': 'Родитель'}; SchoolData.parentToTeacherLink[f] = SchoolData.codeToTeacher[_c.text]!; SchoolData.codeToTeacher.remove(_c.text); Navigator.popUntil(context, (r) => r.isFirst); showAlert(context, "Успешно!"); } else { showAlert(context, "Неверный код"); } } else { SchoolData.pendingRequests.add(PendingUser(fio: f, password: _p.text, role: role)); Navigator.popUntil(context, (r) => r.isFirst); showAlert(context, "Ожидайте подтверждения"); } }, child: const Text("ОТПРАВИТЬ")))]))); }
