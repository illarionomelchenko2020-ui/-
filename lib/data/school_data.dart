class SchoolData {
  // Список заявок на регистрацию
  static final List<PendingUser> pendingRequests = [];
  
  // Входящие учителя: Ключ - ФИО учителя
  // Используем dynamic, чтобы избежать ошибок типизации при создании пустых списков
  static final Map<String, List<dynamic>> teacherInbox = {}; 
  
  // Входящие охраны: Ключ - "НазваниеШколы_Корпус"
  static final Map<String, List<dynamic>> guardInbox = {};

  // Временные коды и связи
  static final Map<String, String> codeToTeacher = {};
  static final Map<String, String> parentToTeacherLink = {};
  
  // Профили пользователей (Анкеты)
  static final Map<String, Map<String, String>> userProfiles = {};

  // Учетные записи (Логин -> Данные)
  static final Map<String, Map<String, String>> users = {
    'admin_1': {'pass': 'pass1', 'role': 'Админ'},
    'admin_2': {'pass': 'pass2', 'role': 'Админ'},
  };
}

// Класс для заявки на регистрацию
class PendingUser {
  final String fio;
  final String password;
  final String role;
  
  PendingUser({
    required this.fio, 
    required this.password, 
    required this.role
  });
}