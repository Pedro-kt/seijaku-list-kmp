package com.yumedev.seijakulistkmp.di

import com.yumedev.seijakulistkmp.features.search.data.remote.ApolloSearchRemoteDataSource
import com.yumedev.seijakulistkmp.features.search.data.remote.SearchRemoteDataSource
import com.yumedev.seijakulistkmp.features.search.data.repository.RecentSearchRepositoryImpl
import com.yumedev.seijakulistkmp.features.search.data.repository.SearchRepositoryImpl
import com.yumedev.seijakulistkmp.features.search.domain.repository.RecentSearchRepository
import com.yumedev.seijakulistkmp.features.search.domain.repository.SearchRepository
import com.yumedev.seijakulistkmp.features.search.domain.usecase.GetTrendingUseCase
import com.yumedev.seijakulistkmp.features.search.domain.usecase.ObserveListStatusesUseCase
import com.yumedev.seijakulistkmp.features.search.domain.usecase.SearchAllUseCase
import com.yumedev.seijakulistkmp.features.search.domain.usecase.SearchCharactersUseCase
import com.yumedev.seijakulistkmp.features.search.domain.usecase.SearchMediaUseCase
import com.yumedev.seijakulistkmp.features.search.presentation.SearchViewModel
import com.yumedev.seijakulistkmp.features.search.presentation.browse.SearchBrowseViewModel
import com.yumedev.seijakulistkmp.features.search.presentation.common.AddToListController
import com.yumedev.seijakulistkmp.features.search.presentation.common.DefaultAddToListController
import com.yumedev.seijakulistkmp.features.search.presentation.common.SearchResultsLoader
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val searchModule = module {
    singleOf(::ApolloSearchRemoteDataSource) bind SearchRemoteDataSource::class
    single<SearchRepository> { SearchRepositoryImpl(remote = get()) }
    singleOf(::RecentSearchRepositoryImpl) bind RecentSearchRepository::class

    factoryOf(::SearchAllUseCase)
    factoryOf(::SearchMediaUseCase)
    factoryOf(::SearchCharactersUseCase)
    factoryOf(::GetTrendingUseCase)
    factoryOf(::ObserveListStatusesUseCase)

    factoryOf(::SearchResultsLoader)
    factoryOf(::DefaultAddToListController) bind AddToListController::class

    viewModel {
        SearchViewModel(
            savedStateHandle = get(),
            resultsLoader = get(),
            addToListController = get(),
            getTrending = get(),
            observeListStatuses = get(),
            recentSearchRepository = get()
        )
    }
    viewModelOf(::SearchBrowseViewModel)
}
