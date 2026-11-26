import 'package:flutter/material.dart';
import '../config/app_config.dart';

class AdminAthletesScreen extends StatefulWidget {
  const AdminAthletesScreen({Key? key}) : super(key: key);

  @override
  State<AdminAthletesScreen> createState() => _AdminAthletesScreenState();
}

class _AdminAthletesScreenState extends State<AdminAthletesScreen> {
  late TextEditingController _fullNameController;
  late TextEditingController _emailController;
  late TextEditingController _usernameController;
  late TextEditingController _passwordController;
  bool _showForm = false;
  String _selectedRole = 'ATHLETE';

  final List<Map<String, String>> _athletes = [
    {
      'fullName': 'John Doe',
      'email': 'john@example.com',
      'username': 'johndoe',
      'role': 'ATHLETE',
    },
    {
      'fullName': 'Jane Smith',
      'email': 'jane@example.com',
      'username': 'janesmith',
      'role': 'ATHLETE',
    },
  ];

  @override
  void initState() {
    super.initState();
    _fullNameController = TextEditingController();
    _emailController = TextEditingController();
    _usernameController = TextEditingController();
    _passwordController = TextEditingController();
  }

  @override
  void dispose() {
    _fullNameController.dispose();
    _emailController.dispose();
    _usernameController.dispose();
    _passwordController.dispose();
    super.dispose();
  }

  void _addAthlete() {
    if (_fullNameController.text.isEmpty ||
        _emailController.text.isEmpty ||
        _usernameController.text.isEmpty ||
        _passwordController.text.isEmpty) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Please fill all fields')),
      );
      return;
    }

    setState(() {
      _athletes.add({
        'fullName': _fullNameController.text,
        'email': _emailController.text,
        'username': _usernameController.text,
        'role': _selectedRole,
      });
      _showForm = false;
      _fullNameController.clear();
      _emailController.clear();
      _usernameController.clear();
      _passwordController.clear();
    });

    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(content: Text('Athlete added successfully')),
    );
  }

  void _deleteAthlete(int index) {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Delete Athlete'),
        content: const Text('Are you sure you want to delete this athlete?'),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('Cancel'),
          ),
          TextButton(
            onPressed: () {
              setState(() {
                _athletes.removeAt(index);
              });
              Navigator.pop(context);
              ScaffoldMessenger.of(context).showSnackBar(
                const SnackBar(content: Text('Athlete deleted')),
              );
            },
            child: const Text('Delete'),
          ),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Manage Athletes'),
        backgroundColor: AppConfig.secondaryColor,
      ),
      body: Column(
        children: [
          Padding(
            padding: const EdgeInsets.all(AppConfig.paddingMedium),
            child: ElevatedButton(
              onPressed: () {
                setState(() {
                  _showForm = !_showForm;
                });
              },
              style: ElevatedButton.styleFrom(
                backgroundColor: AppConfig.primaryColor,
              ),
              child: Text(_showForm ? 'Hide Form' : 'Add Athlete'),
            ),
          ),
          if (_showForm)
            Padding(
              padding: const EdgeInsets.all(AppConfig.paddingMedium),
              child: Card(
                child: Padding(
                  padding: const EdgeInsets.all(AppConfig.paddingMedium),
                  child: Column(
                    children: [
                      TextField(
                        controller: _fullNameController,
                        decoration: InputDecoration(
                          labelText: 'Full Name',
                          border: OutlineInputBorder(
                            borderRadius: BorderRadius.circular(AppConfig.borderRadiusMedium),
                          ),
                        ),
                      ),
                      const SizedBox(height: 12),
                      TextField(
                        controller: _emailController,
                        keyboardType: TextInputType.emailAddress,
                        decoration: InputDecoration(
                          labelText: 'Email',
                          border: OutlineInputBorder(
                            borderRadius: BorderRadius.circular(AppConfig.borderRadiusMedium),
                          ),
                        ),
                      ),
                      const SizedBox(height: 12),
                      TextField(
                        controller: _usernameController,
                        decoration: InputDecoration(
                          labelText: 'Username',
                          border: OutlineInputBorder(
                            borderRadius: BorderRadius.circular(AppConfig.borderRadiusMedium),
                          ),
                        ),
                      ),
                      const SizedBox(height: 12),
                      TextField(
                        controller: _passwordController,
                        obscureText: true,
                        decoration: InputDecoration(
                          labelText: 'Password',
                          border: OutlineInputBorder(
                            borderRadius: BorderRadius.circular(AppConfig.borderRadiusMedium),
                          ),
                        ),
                      ),
                      const SizedBox(height: 12),
                      DropdownButtonFormField<String>(
                        value: _selectedRole,
                        items: const [
                          DropdownMenuItem(value: 'ATHLETE', child: Text('Athlete')),
                          DropdownMenuItem(value: 'ADMIN', child: Text('Admin')),
                        ],
                        onChanged: (value) {
                          setState(() {
                            _selectedRole = value ?? 'ATHLETE';
                          });
                        },
                        decoration: InputDecoration(
                          labelText: 'Role',
                          border: OutlineInputBorder(
                            borderRadius: BorderRadius.circular(AppConfig.borderRadiusMedium),
                          ),
                        ),
                      ),
                      const SizedBox(height: 16),
                      SizedBox(
                        width: double.infinity,
                        child: ElevatedButton(
                          onPressed: _addAthlete,
                          style: ElevatedButton.styleFrom(
                            backgroundColor: AppConfig.primaryColor,
                          ),
                          child: const Text('Add Athlete'),
                        ),
                      ),
                    ],
                  ),
                ),
              ),
            ),
          Expanded(
            child: _athletes.isEmpty
                ? const Center(
                    child: Text('No athletes yet'),
                  )
                : ListView.builder(
                    itemCount: _athletes.length,
                    itemBuilder: (context, index) {
                      final athlete = _athletes[index];
                      return Card(
                        margin: const EdgeInsets.symmetric(
                          horizontal: AppConfig.paddingMedium,
                          vertical: 8,
                        ),
                        child: ListTile(
                          title: Text(athlete['fullName'] ?? ''),
                          subtitle: Text(
                            '${athlete['username']} (${athlete['role']})',
                          ),
                          trailing: IconButton(
                            icon: const Icon(Icons.delete, color: AppConfig.dangerColor),
                            onPressed: () => _deleteAthlete(index),
                          ),
                        ),
                      );
                    },
                  ),
          ),
        ],
      ),
    );
  }
}
