#include <iostream>
#include <vector>

int largestProductSubarray(vector<int> & arr){
    int n = arr.size();
    if(n == 0) return 0;

    vector<int> prefixProduct(n, 1);
    vector<int> suffixProduct(n, 1);

    for(int idx = 0; idx < n; idx++){
        if(arr[idx] == 0){
            prefixProduct[idx] = 0;
        } else {
            prefixProduct[idx] = (idx == 0 ? 1 : prefixProduct[idx - 1]) * arr[idx];
        }
    }

    for(int idx = n - 1; idx >= 0; idx--){
        if(arr[idx] == 0)
            suffixProduct[idx] = 0;
        else {
            suffixProduct[idx] = (idx == n - 1 ? 1 : suffixProduct[idx + 1]) * arr[idx];
        }
    }

    int maxProduct = 0;
    for(int idx = 0; idx < n; idx++){
        maxProduct = max(maxProduct, max(prefixProduct[idx], suffixProduct[idx]));
    }

    return maxProduct;
}

// 0 1 2 3 4 5 6 7 8 9 10 11
// m a c b o o k a p p l e
bool isDictionaryWord(string & str, int si, unordered_set<string> & wordDict){
    if(si == str.length()){
        return true;
    }
    bool res = false;
    for(int idx = si + 1; idx < str.length(); idx++){
        string substr = str.substr(si, idx);
        if(wordDict.find(substr) != wordDict.end()){
            res = res || isDictionaryWord(str, idx, wordDict);
        }
    }
    return res;
}

int isDictionaryWord(string & str, int si, unordered_set<string> & wordDict, vector<int> & dp){
    if(si == str.length()){
        return dp[si] = 1;
    }

    if(dp[si] != -1){
        return dp[si];
    }

    bool res = false;
    for(int idx = si + 1; idx < str.length(); idx++){
        string subst = str.substr(si, idx);
        if(wordDict.find(substr) != wordDict.end()){
            res = res || isDictionaryWord(str, idx, wordDict);
        }
    }
    return dp[si] = res ? 1 : 0;
}


bool isDictionaryWord(string & str, vector<string> & words){
    int n = str.length();
    unordered_set<string> wordDict;
    for(string word : words){
        wordDict.insert(word);
    }
    int si = 0;
    vector<int> dp(n + 1, -1);
    // return isDictionaryWord(str, si, wordDict);
    return isDictionaryWord(str, si, wordDict, dp) == 1;
}




int main(){
    vector<int> arr = {2,3,-2,4};
    cout << largestProductSubarray(arr) << endl;
    return 0;
}