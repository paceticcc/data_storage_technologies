#include <iostream>
#include <fstream>
#include <map>
#include <string>

struct TreeNode 
{
	std::string name;
	TreeNode* left;
	TreeNode* right;
};

std::map<char, int> CountWords(std::ifstream file)
{
	std::map<char, int> result;
	if (file.is_open())
	{
		std::string line;
		while (std::getline(file, line))
		{
			while()
		}
	}
}

int main()
{

}